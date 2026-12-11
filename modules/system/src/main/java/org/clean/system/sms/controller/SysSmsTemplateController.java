package org.clean.system.sms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.system.sms.dto.SmsTemplateDTO;
import org.clean.system.sms.service.SysSmsTemplateService;
import org.clean.system.sms.vo.SmsTemplateVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/sms/template")
@RequiredArgsConstructor
public class SysSmsTemplateController {

    private final SysSmsTemplateService templateService;

    @GetMapping("/list")
    @SaCheckPermission("system:sms:view")
    public R<List<SmsTemplateVO>> list(@RequestParam(required = false) Long platformId,
                                       @RequestParam(required = false) String scene,
                                       @RequestParam(required = false) Integer state) {
        return R.ok(templateService.list(platformId, scene, state));
    }

    @GetMapping("/{id}")
    @SaCheckPermission("system:sms:view")
    public R<SmsTemplateVO> getById(@PathVariable Long id) {
        return R.ok(templateService.getById(id));
    }

    @PostMapping
    @SaCheckPermission("system:sms:template:save")
    @OperateType.Log(title = "保存短信模板", operateType = OperateType.INSERT, module = "system", targetType = "smsTemplate")
    public R<Void> save(@Valid @RequestBody SmsTemplateDTO dto) {
        templateService.save(dto);
        return R.ok();
    }

    @PutMapping
    @SaCheckPermission("system:sms:template:save")
    @OperateType.Log(title = "更新短信模板", operateType = OperateType.UPDATE, module = "system", targetType = "smsTemplate")
    public R<Void> update(@Valid @RequestBody SmsTemplateDTO dto) {
        templateService.update(dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("system:sms:template:delete")
    @OperateType.Log(title = "删除短信模板", operateType = OperateType.DELETE, module = "system", targetType = "smsTemplate")
    public R<Void> delete(@PathVariable Long id) {
        templateService.delete(id);
        return R.ok();
    }

    @PutMapping("/{id}/state")
    @SaCheckPermission("system:sms:template:save")
    @OperateType.Log(title = "更新短信模板状态", operateType = OperateType.UPDATE, module = "system", targetType = "smsTemplate")
    public R<Void> updateState(@PathVariable Long id, @RequestParam Integer state) {
        templateService.updateState(id, state);
        return R.ok();
    }
}
