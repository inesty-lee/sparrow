package org.clean.system.attachment.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.attachment.dto.StorageConfigDTO;
import org.clean.system.attachment.service.SysStorageConfigService;
import org.clean.system.attachment.vo.StorageConfigVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.clean.common.log.OperateType;

/**
 * 存储配置管理
 */
@RestController
@RequestMapping("/sys/storage-config")
@RequiredArgsConstructor
public class SysStorageConfigController {

    private final SysStorageConfigService storageConfigService;

    /**
     * 获取所有存储配置
     */
    @GetMapping("/list")
    public R<List<StorageConfigVO>> list() {
        return R.ok(storageConfigService.list());
    }

    /**
     * 获取配置详情
     */
    @GetMapping("/{id}")
    public R<StorageConfigVO> getById(@PathVariable Long id) {
        return R.ok(storageConfigService.getById(id));
    }

    /**
     * 新增配置
     */
    @PostMapping
    @SaCheckPermission("system:storage:save")
    @OperateType.Log(title = "保存存储配置", operateType = OperateType.INSERT, module = "system", targetType = "storageConfig")
    public R<Void> save(@Valid @RequestBody StorageConfigDTO dto) {
        storageConfigService.save(dto);
        return R.ok();
    }

    /**
     * 修改配置
     */
    @PutMapping
    @SaCheckPermission("system:storage:save")
    @OperateType.Log(title = "更新存储配置", operateType = OperateType.UPDATE, module = "system", targetType = "storageConfig")
    public R<Void> update(@Valid @RequestBody StorageConfigDTO dto) {
        storageConfigService.update(dto);
        return R.ok();
    }

    /**
     * 删除配置
     */
    @DeleteMapping("/{id}")
    @SaCheckPermission("system:storage:delete")
    @OperateType.Log(title = "删除存储配置", operateType = OperateType.DELETE, module = "system", targetType = "storageConfig")
    public R<Void> delete(@PathVariable Long id) {
        storageConfigService.delete(id);
        return R.ok();
    }

    /**
     * 设为默认
     */
    @PutMapping("/{id}/default")
    @SaCheckPermission("system:storage:setDefault")
    @OperateType.Log(title = "设为默认", operateType = OperateType.UPDATE, module = "system", targetType = "storageConfig")
    public R<Void> setDefault(@PathVariable Long id) {
        storageConfigService.setDefault(id);
        return R.ok();
    }

    /**
     * 更新状态（启用/禁用）
     */
    @PutMapping("/{id}/state")
    @SaCheckPermission("system:storage:state")
    @OperateType.Log(title = "更新状态", operateType = OperateType.UPDATE, module = "system", targetType = "storageConfig")
    public R<Void> updateState(@PathVariable Long id, @RequestParam Integer state) {
        storageConfigService.updateState(id, state);
        return R.ok();
    }

    /**
     * 测试连接
     */
    @PostMapping("/{id}/test")
    @SaCheckPermission("system:storage:test")
    @OperateType.Log(title = "测试连接", operateType = OperateType.INSERT, module = "system", targetType = "storageConfig")
    public R<Boolean> testConnection(@PathVariable Long id) {
        boolean result = storageConfigService.testConnection(id);
        return R.ok(result);
    }
}
