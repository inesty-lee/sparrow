package org.clean.system.menu.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.lang.tree.Tree;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.menu.dto.MenuAddDTO;
import org.clean.system.menu.dto.MenuUpdateDTO;
import org.clean.system.menu.service.SysMenuService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.clean.common.log.OperateType;

@RestController
@RequiredArgsConstructor
@RequestMapping("menu")
@Tag(name = "菜单管理")
public class SysMenuController {

    private final SysMenuService menuService;


    @GetMapping(value = "tree")
    @Operation(summary = "全部树菜单")
    public R<List<Tree<Long>>> getTree(Long parentId) {
        return R.ok(menuService.listAllMenuTree(parentId));
    }

    @PostMapping("add")
    @SaCheckPermission("system:menu:add")
    @Operation(summary = "添加菜单")
    @OperateType.Log(title = "添加菜单", operateType = OperateType.INSERT, module = "system", targetType = "menu")
    public R<?> save(@Validated @RequestBody MenuAddDTO menuDTO) {
        Long id = menuService.saveMenu(menuDTO);
        return R.ok(Map.of("id", id));
    }

    @PostMapping("update")
    @SaCheckPermission("system:menu:update")
    @Operation(summary = "更新菜单")
    @OperateType.Log(title = "更新菜单", operateType = OperateType.UPDATE, module = "system", targetType = "menu")
    public R<?> update(@Validated @RequestBody MenuUpdateDTO menuDTO) {
        menuService.updateMenu(menuDTO);
        return R.ok();
    }

    @PostMapping("delete")
    @SaCheckPermission("system:menu:delete")
    @Operation(summary = "删除菜单")
    @OperateType.Log(title = "删除菜单", operateType = OperateType.DELETE, module = "system", targetType = "menu")
    public R<?> removeByIds(@RequestBody ArrayList<Long> ids) {
        menuService.removeMenuByIds(ids);
        return R.ok();
    }
}
