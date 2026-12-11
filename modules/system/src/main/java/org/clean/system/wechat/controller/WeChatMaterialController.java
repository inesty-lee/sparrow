package org.clean.system.wechat.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.wechat.entity.SysWechatMaterial;
import org.clean.system.wechat.service.WeChatMaterialService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("/wechat/material")
@RequiredArgsConstructor
public class WeChatMaterialController {

    private final WeChatMaterialService materialService;

    @GetMapping("page")
    @SaCheckPermission("system:wechat:material:manage")
    public R<Page<SysWechatMaterial>> page(@RequestParam(defaultValue = "1") Integer pageNumber,
                                           @RequestParam(defaultValue = "10") Integer pageSize,
                                           Long accountId, String materialType) {
        return R.ok(materialService.page(pageNumber, pageSize, accountId, materialType));
    }

    @PostMapping("sync/{accountId}")
    @SaCheckPermission("system:wechat:material:manage")
    @OperateType.Log(title = "同步微信素材", operateType = OperateType.UPDATE, module = "system", targetType = "wechatMaterial")
    public R<Integer> sync(@PathVariable Long accountId, @RequestParam String type) {
        return R.ok(materialService.sync(accountId, type));
    }

    @PostMapping("upload")
    @SaCheckPermission("system:wechat:material:manage")
    @OperateType.Log(title = "上传微信素材", operateType = OperateType.INSERT, module = "system", targetType = "wechatMaterial")
    public R<SysWechatMaterial> upload(@RequestParam Long accountId,
                                       @RequestParam String type,
                                       @RequestParam("file") MultipartFile file) {
        return R.ok(materialService.upload(accountId, type, file));
    }

    @DeleteMapping("delete/{id}")
    @SaCheckPermission("system:wechat:material:manage")
    @OperateType.Log(title = "删除微信素材", operateType = OperateType.DELETE, module = "system", targetType = "wechatMaterial")
    public R<?> delete(@PathVariable Long id) {
        materialService.delete(id);
        return R.ok();
    }
}
