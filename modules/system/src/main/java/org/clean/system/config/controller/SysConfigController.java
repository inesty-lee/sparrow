package org.clean.system.config.controller;

import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.config.entity.SysConfig;
import org.clean.system.config.service.SysConfigService;
import org.springframework.web.bind.annotation.*;
import org.clean.common.log.OperateType;

/**
 * 系统参数配置管理
 */
@Tag(name = "系统参数配置")
@RestController
@RequestMapping("/system/config")
@RequiredArgsConstructor
public class SysConfigController {

    private final SysConfigService configService;

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public R<Page<SysConfig>> page(Page<SysConfig> page, @RequestParam(required = false) String keyword) {
        return R.ok(configService.page(page, keyword));
    }

    @Operation(summary = "按键读取参数值")
    @GetMapping("/key/{key}")
    public R<Object> getValue(@PathVariable String key) {
        // 显式转型 Object：避免命中 R.ok(String message) 重载把参数值塞进 message 字段
        return R.ok((Object) configService.getValue(key, null));
    }

    @Operation(summary = "新增参数")
    @PostMapping("/save")
    @OperateType.Log(title = "新增参数", operateType = OperateType.INSERT, module = "system", targetType = "config")
    public R<?> save(@RequestBody SysConfig config) {
        configService.save(config);
        return R.ok();
    }

    @Operation(summary = "修改参数")
    @PostMapping("/update")
    @OperateType.Log(title = "修改参数", operateType = OperateType.UPDATE, module = "system", targetType = "config")
    public R<?> update(@RequestBody SysConfig config) {
        configService.update(config);
        return R.ok();
    }

    @Operation(summary = "删除参数")
    @DeleteMapping("/{id}")
    @OperateType.Log(title = "删除参数", operateType = OperateType.DELETE, module = "system", targetType = "config")
    public R<?> delete(@PathVariable Long id) {
        configService.delete(id);
        return R.ok();
    }
}
