package org.clean.system.wechat.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.wechat.dto.WeChatFanRemarkDTO;
import org.clean.system.wechat.dto.WeChatFanTagDTO;
import org.clean.system.wechat.entity.SysWechatFan;
import org.clean.system.wechat.service.WeChatFanService;
import org.springframework.web.bind.annotation.*;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("/wechat/fan")
@RequiredArgsConstructor
public class WeChatFanController {

    private final WeChatFanService fanService;

    @GetMapping("page")
    @SaCheckPermission("system:wechat:fan:list")
    public R<Page<SysWechatFan>> page(@RequestParam(defaultValue = "1") Integer pageNumber,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      Long accountId, String nickname, String openId, Integer subscribeStatus) {
        return R.ok(fanService.page(pageNumber, pageSize, accountId, nickname, openId, subscribeStatus));
    }

    @PostMapping("sync/{accountId}")
    @SaCheckPermission("system:wechat:fan:sync")
    @OperateType.Log(title = "同步微信粉丝", operateType = OperateType.UPDATE, module = "system", targetType = "wechatFan")
    public R<Integer> sync(@PathVariable Long accountId) {
        return R.ok(fanService.sync(accountId));
    }

    @PutMapping("remark")
    @SaCheckPermission("system:wechat:fan:sync")
    @OperateType.Log(title = "备注微信粉丝", operateType = OperateType.UPDATE, module = "system", targetType = "wechatFan")
    public R<?> remark(@RequestBody WeChatFanRemarkDTO dto) {
        fanService.updateRemark(dto);
        return R.ok();
    }

    @PostMapping("tag")
    @SaCheckPermission("system:wechat:tag:manage")
    @OperateType.Log(title = "设置标签微信粉丝", operateType = OperateType.UPDATE, module = "system", targetType = "wechatFan")
    public R<?> tag(@RequestBody WeChatFanTagDTO dto) {
        fanService.batchTag(dto);
        return R.ok();
    }
}
