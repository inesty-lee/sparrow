package org.clean.system.dict.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.dict.dto.DictModifyDTO;
import org.clean.system.dict.dto.DictSaveDTO;
import org.clean.system.dict.entity.SysDict;
import org.clean.system.dict.query.DictPageQuery;
import org.clean.system.dict.service.SysDictService;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("dict")
@RequiredArgsConstructor
@Tag(name = "字典管理")
public class SysDictController {

    private final SysDictService dictService;

    @GetMapping("page")
    @Operation(summary = "字典-分页")
    public R<Page<SysDict>> page(Page<SysDict> dictPage, DictPageQuery dictPageQuery) {
        Page<SysDict> page = dictService.pageDict(dictPage, dictPageQuery);
        return R.ok(page);
    }

    @GetMapping("list")
    @Operation(summary = "字典-列表")
    public R<List<SysDict>> list(DictPageQuery dictPageQuery) {
        List<SysDict> list = dictService.listDict(dictPageQuery);
        return R.ok(list);
    }

    @GetMapping("tree")
    @Operation(summary = "字典-树形结构（顶层分页）")
    public R<Page<SysDict>> tree(Page<SysDict> page, DictPageQuery dictPageQuery) {
        Page<SysDict> result = dictService.tree(page, dictPageQuery);
        return R.ok(result);
    }

    @PostMapping("save")
    @Operation(summary = "添加字典")
    @SaCheckPermission("system:dict:add")
    @OperateType.Log(title = "添加字典", operateType = OperateType.INSERT, module = "system", targetType = "dict")
    public R<?> saveDict(@RequestBody DictSaveDTO dictSaveDTO) {
        dictService.saveDict(dictSaveDTO);
        return R.ok();
    }

    @PostMapping("update")
    @Operation(summary = "更新字典")
    @SaCheckPermission("system:dict:update")
    @OperateType.Log(title = "更新字典", operateType = OperateType.UPDATE, module = "system", targetType = "dict")
    public R<?> update(@RequestBody DictModifyDTO dictModifyDTO) {
        dictService.updateDict(dictModifyDTO);
        return R.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除字典")
    @SaCheckPermission("system:dict:delete")
    @OperateType.Log(title = "删除字典", operateType = OperateType.DELETE, module = "system", targetType = "dict")
    public R<?> delete(@RequestParam Serializable serializableId) {
        dictService.deleteDict(serializableId);
        return R.ok();
    }

}
