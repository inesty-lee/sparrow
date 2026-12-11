package org.clean.system.online;

import cn.dev33.satoken.session.SaSession;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.AuthRealm;
import org.clean.common.secure.AuthRealmManager;
import org.clean.common.secure.SessionUser;
import org.clean.common.secure.TenantContextHolder;
import org.clean.system.sse.SsePushService;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import org.clean.common.log.OperateType;

/**
 * 在线用户管理：枚举 Sa-Token 登录会话，支持关键词过滤与强退。
 *
 * <p>注意 Sa-Token 的查询契约：{@code searchSessionId} 返回的是<b>完整会话键</b>
 * （形如 {tokenName}:login:session:{loginId}），必须配合
 * {@code getSessionBySessionId}（isCreate=false，不存在时返回 null）读取，
 * 不能把完整键当作 loginId 传给 getSessionByLoginId——后者默认会创建会话，产生垃圾键。
 */
@Tag(name = "在线用户管理")
@RestController
@RequestMapping("/system/online")
@RequiredArgsConstructor
public class SysOnlineController {

    /** 会话枚举上限（超过此规模的部署建议接入专用监控） */
    private static final int MAX_SCAN = 10000;

    private final SsePushService ssePushService;

    @Operation(summary = "在线用户分页（keyword 匹配账号/昵称）")
    @GetMapping("/page")
    public R<Map<String, Object>> page(@RequestParam(defaultValue = "1") int pageNumber,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) String keyword) {
        SessionUser current = AuthContextHolder.getUser();
        boolean platformOperator = current != null && "PLATFORM".equals(current.getUserCategory());
        Long currentTenantId = TenantContextHolder.getTenantId();

        List<Map<String, Object>> rows = new ArrayList<>();
        // 依次扫描管理端、商家端、消费者端三个认证域
        for (AuthRealm realm : List.of(AuthRealm.ADMIN, AuthRealm.B, AuthRealm.C)) {
            List<String> sessionKeys = AuthRealmManager.logic(realm)
                    .searchSessionId("", 0, MAX_SCAN, true);
            for (String sessionKey : sessionKeys) {
                // isCreate=false：会话不存在返回 null，不产生副作用
                SaSession session = AuthRealmManager.logic(realm).getSessionBySessionId(sessionKey);
                if (session == null) {
                    continue;
                }
                SessionUser user = AuthContextHolder.getUserBySessionKey(realm, sessionKey);
                if (user == null) {
                    continue;
                }
                // 非平台账号只能看到当前租户的在线用户
                if (!platformOperator && currentTenantId != null
                        && !currentTenantId.equals(user.getTenantId())) {
                    continue;
                }
                boolean hit = keyword == null || keyword.isBlank()
                        || (user.getUsername() != null && user.getUsername().contains(keyword))
                        || (user.getNickname() != null && user.getNickname().contains(keyword));
                if (!hit) {
                    continue;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                // 强退接口按 loginId 定位用户，不能用 session.getId()（那是完整会话键）
                row.put("loginId", String.valueOf(session.getLoginId()));
                row.put("rowKey", realm.getCode() + ":" + session.getLoginId());
                row.put("realm", realm.getCode());
                row.put("clientId", user.getClientId());
                row.put("userId", user.getUserId());
                row.put("username", user.getUsername());
                row.put("nickname", user.getNickname());
                row.put("userCategory", user.getUserCategory());
                row.put("tenantId", user.getTenantId());
                row.put("loginTime", session.getCreateTime());
                rows.add(row);
            }
        }

        int total = rows.size();
        int from = Math.min(Math.max(pageNumber - 1, 0) * pageSize, total);
        int to = Math.min(from + pageSize, total);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("pageNumber", pageNumber);
        result.put("pageSize", pageSize);
        result.put("totalRow", total);
        result.put("records", rows.subList(from, to));
        return R.ok(result);
    }

    @Operation(summary = "强制下线")
    @PostMapping("/kick/{loginId}")
    @OperateType.Log(title = "强制下线", operateType = OperateType.INSERT, module = "system", targetType = "online")
    public R<?> kick(@PathVariable String loginId,
                     @RequestParam(defaultValue = "admin") String realm) {
        AuthRealm targetRealm = AuthRealm.fromCode(realm);
        if (targetRealm == null || targetRealm == AuthRealm.OPEN) {
            throw new BusinessException("不支持的认证域: " + realm);
        }
        SessionUser current = AuthContextHolder.getUser();
        SessionUser target = AuthContextHolder.getUser(targetRealm, loginId);
        boolean platformOperator = current != null && "PLATFORM".equals(current.getUserCategory());
        Long currentTenantId = TenantContextHolder.getTenantId();
        if (!platformOperator && (target == null || currentTenantId == null
                || !currentTenantId.equals(target.getTenantId()))) {
            throw new BusinessException("无权操作其他租户的在线用户");
        }
        // 先关闭该用户的 SSE 推送连接（token 只在建连时校验，不关会继续收推送），再踢下线
        try {
            ssePushService.closeUser(Long.valueOf(loginId));
        } catch (NumberFormatException e) {
            // loginId 非数字形态时无法定位连接（当前登录体系以 userId 作为 loginId）
        }
        AuthRealmManager.logic(targetRealm).kickout(loginId);
        return R.ok("已强制下线");
    }
}
