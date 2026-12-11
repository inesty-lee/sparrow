package org.clean.system.wechat.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.alibaba.fastjson2.JSONObject;
import com.mybatisflex.core.paginate.Page;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.wechat.dto.WeChatMenuSaveDTO;
import org.clean.system.wechat.entity.SysWechatMaterial;
import org.clean.system.wechat.entity.SysWechatMenu;
import org.clean.system.wechat.service.WeChatMaterialService;
import org.clean.system.wechat.service.WeChatMenuService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("/wechat/menu")
@RequiredArgsConstructor
public class WeChatMenuController {

    private final WeChatMenuService menuService;
    private final WeChatMaterialService materialService;

    @GetMapping("list")
    @SaCheckPermission("system:wechat:menu:list")
    public R<List<SysWechatMenu>> list(@RequestParam Long accountId) {
        return R.ok(menuService.list(accountId));
    }

    @PostMapping("save")
    @SaCheckPermission("system:wechat:menu:publish")
    @OperateType.Log(title = "保存微信菜单", operateType = OperateType.INSERT, module = "system", targetType = "wechatMenu")
    public R<SysWechatMenu> save(@RequestBody WeChatMenuSaveDTO dto) {
        return R.ok(menuService.save(dto));
    }

    /**
     * 菜单配置时选择素材，复用素材库数据但使用菜单查看权限。
     */
    @GetMapping("material/page")
    @SaCheckPermission("system:wechat:menu:list")
    public R<Page<SysWechatMaterial>> materialPage(@RequestParam(defaultValue = "1") Integer pageNumber,
                                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                                   @RequestParam Long accountId,
                                                   @RequestParam(required = false) String materialType) {
        return R.ok(materialService.page(pageNumber, pageSize, accountId, materialType));
    }

    @DeleteMapping("delete/{id}")
    @SaCheckPermission("system:wechat:menu:publish")
    @OperateType.Log(title = "删除微信菜单", operateType = OperateType.DELETE, module = "system", targetType = "wechatMenu")
    public R<?> delete(@PathVariable Long id) {
        menuService.delete(id);
        return R.ok();
    }

    @PostMapping("publish/{accountId}")
    @SaCheckPermission("system:wechat:menu:publish")
    @OperateType.Log(title = "发布微信菜单", operateType = OperateType.UPDATE, module = "system", targetType = "wechatMenu")
    public R<JSONObject> publish(@PathVariable Long accountId) {
        return R.ok(menuService.publish(accountId));
    }

    @GetMapping("remote/{accountId}")
    @SaCheckPermission("system:wechat:menu:list")
    public R<JSONObject> remote(@PathVariable Long accountId) {
        return R.ok(menuService.remote(accountId));
    }

    @PostMapping("sync/{accountId}")
    @SaCheckPermission("system:wechat:menu:publish")
    @OperateType.Log(title = "同步微信菜单", operateType = OperateType.UPDATE, module = "system", targetType = "wechatMenu")
    public R<Integer> sync(@PathVariable Long accountId) {
        return R.ok(menuService.syncFromRemote(accountId));
    }
}
