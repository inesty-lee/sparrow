package org.clean.system.wechat.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.wechat.dto.WeChatAutoReplySaveDTO;
import org.clean.system.wechat.entity.SysWechatAutoReply;
import org.clean.system.wechat.service.WeChatAutoReplyService;
import org.springframework.web.bind.annotation.*;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("/wechat/autoReply")
@RequiredArgsConstructor
public class WeChatAutoReplyController {

    private final WeChatAutoReplyService autoReplyService;

    @GetMapping("page")
    @SaCheckPermission("system:wechat:autoReply:manage")
    public R<Page<SysWechatAutoReply>> page(@RequestParam(defaultValue = "1") Integer pageNumber,
                                            @RequestParam(defaultValue = "10") Integer pageSize,
                                            Long accountId) {
        return R.ok(autoReplyService.page(pageNumber, pageSize, accountId));
    }

    @PostMapping("save")
    @SaCheckPermission("system:wechat:autoReply:manage")
    @OperateType.Log(title = "保存自动回复", operateType = OperateType.INSERT, module = "system", targetType = "wechatAutoReply")
    public R<SysWechatAutoReply> save(@RequestBody WeChatAutoReplySaveDTO dto) {
        return R.ok(autoReplyService.save(dto));
    }

    @DeleteMapping("delete/{id}")
    @SaCheckPermission("system:wechat:autoReply:manage")
    @OperateType.Log(title = "删除自动回复", operateType = OperateType.DELETE, module = "system", targetType = "wechatAutoReply")
    public R<?> delete(@PathVariable Long id) {
        autoReplyService.delete(id);
        return R.ok();
    }
}
