package org.clean.system.wechat.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.wechat.dto.WeChatTagSaveDTO;
import org.clean.system.wechat.entity.SysWechatTag;
import org.clean.system.wechat.service.WeChatTagService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("/wechat/tag")
@RequiredArgsConstructor
public class WeChatTagController {

    private final WeChatTagService tagService;

    @GetMapping("list")
    @SaCheckPermission("system:wechat:tag:manage")
    public R<List<SysWechatTag>> list(@RequestParam Long accountId) {
        return R.ok(tagService.list(accountId));
    }

    @PostMapping("sync/{accountId}")
    @SaCheckPermission("system:wechat:tag:manage")
    @OperateType.Log(title = "同步微信标签", operateType = OperateType.UPDATE, module = "system", targetType = "wechatTag")
    public R<Integer> sync(@PathVariable Long accountId) {
        return R.ok(tagService.sync(accountId));
    }

    @PostMapping("create")
    @SaCheckPermission("system:wechat:tag:manage")
    @OperateType.Log(title = "新增微信标签", operateType = OperateType.INSERT, module = "system", targetType = "wechatTag")
    public R<SysWechatTag> create(@RequestBody WeChatTagSaveDTO dto) {
        return R.ok(tagService.create(dto.getAccountId(), dto.getName()));
    }

    @PutMapping("update")
    @SaCheckPermission("system:wechat:tag:manage")
    @OperateType.Log(title = "更新微信标签", operateType = OperateType.UPDATE, module = "system", targetType = "wechatTag")
    public R<?> update(@RequestBody WeChatTagSaveDTO dto) {
        tagService.update(dto.getAccountId(), dto.getTagId(), dto.getName());
        return R.ok();
    }

    @DeleteMapping("delete")
    @SaCheckPermission("system:wechat:tag:manage")
    @OperateType.Log(title = "删除微信标签", operateType = OperateType.DELETE, module = "system", targetType = "wechatTag")
    public R<?> delete(@RequestParam Long accountId, @RequestParam Long tagId) {
        tagService.delete(accountId, tagId);
        return R.ok();
    }
}
