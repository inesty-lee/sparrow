package org.clean.common.log;

import cn.hutool.core.util.URLUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.TenantContextHolder;
import org.clean.common.utils.SpringContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 登录日志记录工具类
 */
@Slf4j
public class LoginLogHelper {

    /**
     * 记录登录成功日志
     * @param costTime 登录耗时（毫秒）
     */
    public static void recordLoginSuccess(Long userId, String username, long costTime) {
        try {
            SysLogDTO dto = SysLogDTO.createLoginLog();
            dto.setOperatorId(userId);
            dto.setOperator(username);
            dto.setTitle("用户登录成功");
            dto.setModuleName("auth");
            dto.setRequestState(RequestState.NORMAL.getState());
            fillRequestInfo(dto, costTime);
            publishLogEvent(dto);
        } catch (Exception e) {
            log.error("记录登录成功日志失败", e);
        }
    }

    /**
     * 记录登录失败日志
     * @param costTime 登录耗时（毫秒）
     */
    public static void recordLoginFailed(String username, String reason, long costTime) {
        try {
            SysLogDTO dto = SysLogDTO.createLoginLog();
            dto.setOperatorId(-1L);
            dto.setOperator(username);
            dto.setTitle("用户登录失败");
            dto.setModuleName("auth");
            dto.setRequestState(RequestState.ERROR.getState());
            dto.setException(reason);
            fillRequestInfo(dto, costTime);
            publishLogEvent(dto);
        } catch (Exception e) {
            log.error("记录登录失败日志失败", e);
        }
    }

    /**
     * 记录登出日志
     * @param costTime 登出耗时（毫秒）
     */
    public static void recordLogout(Long userId, String username, long costTime) {
        try {
            SysLogDTO dto = SysLogDTO.createLoginLog();
            dto.setOperatorId(userId);
            dto.setOperator(username);
            dto.setTitle("用户退出登录");
            dto.setModuleName("auth");
            dto.setOperateType(OperateType.OTHER.ordinal());
            dto.setRequestState(RequestState.NORMAL.getState());
            fillRequestInfo(dto, costTime);
            publishLogEvent(dto);
        } catch (Exception e) {
            log.error("记录登出日志失败", e);
        }
    }

    /**
     * 填充请求信息
     */
    private static void fillRequestInfo(SysLogDTO dto, long costTime) {
        // 租户ID在当前请求线程获取，异步写日志时上下文会丢失
        dto.setTenantId(TenantContextHolder.getCurrentTenantId());
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                dto.setRemoteAddr(JakartaServletUtil.getClientIP(request));
                dto.setRequestUri(URLUtil.getPath(request.getRequestURI()));
                dto.setRequestMethod(request.getMethod());
                dto.setUserAgent(request.getHeader(HttpHeaders.USER_AGENT));
            }
        } catch (Exception e) {
            log.warn("获取请求信息失败", e);
        }
        dto.setCostTime(costTime);
    }

    /**
     * 发布日志事件
     */
    private static void publishLogEvent(SysLogDTO dto) {
        SpringContextHolder.publishEvent(new SysLogEvent(dto));
    }
}
