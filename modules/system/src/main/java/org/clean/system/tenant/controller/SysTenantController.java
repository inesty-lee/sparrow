package org.clean.system.tenant.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaIgnore;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.tenant.dto.TenantModifyDTO;
import org.clean.system.tenant.dto.TenantSaveDTO;
import org.clean.system.tenant.entity.SysTenant;
import org.clean.system.tenant.query.TenantPageQuery;
import org.clean.system.tenant.service.SysTenantService;
import org.clean.system.tenant.vo.TenantInfoVO;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("tenant")
@RequiredArgsConstructor
@Tag(name = "租户管理")
public class SysTenantController {

    private final SysTenantService tenantService;

    @GetMapping("page")
    @Operation(summary = "租户-分页")
    public R<Page<SysTenant>> page(Page<SysTenant> tenantPage, TenantPageQuery tenantPageQuery) {
        Page<SysTenant> page = tenantService.pageTenant(tenantPage, tenantPageQuery);
        return R.ok(page);
    }

    @PostMapping("save")
    @Operation(summary = "添加租户")
    @SaCheckPermission("system:tenant:add")
    @OperateType.Log(title = "添加租户", operateType = OperateType.INSERT, module = "system", targetType = "tenant")
    public R<?> saveTenant(@RequestBody TenantSaveDTO tenantSaveDTO) {
        tenantService.saveTenant(tenantSaveDTO);
        return R.ok();
    }

    @PostMapping("update")
    @Operation(summary = "更新租户")
    @SaCheckPermission("system:tenant:update")
    @OperateType.Log(title = "更新租户", operateType = OperateType.UPDATE, module = "system", targetType = "tenant")
    public R<?> update(@RequestBody TenantModifyDTO tenantModifyDTO) {
        tenantService.updateTenant(tenantModifyDTO);
        return R.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除租户")
    @SaCheckPermission("system:tenant:delete")
    @OperateType.Log(title = "删除租户", operateType = OperateType.DELETE, module = "system", targetType = "tenant")
    public R<?> delete(@RequestParam Serializable serializableId) {
        tenantService.deleteTenant(serializableId);
        return R.ok();
    }

    @GetMapping("info/{code}")
    @Operation(summary = "根据租户编码查询租户信息（公开接口）")
    @SaIgnore
    public R<TenantInfoVO> getTenantInfo(@PathVariable String code) {
        TenantInfoVO vo = tenantService.getTenantInfo(code);
        if (vo == null) {
            return R.fail("租户不存在");
        }
        return R.ok(vo);
    }
}
