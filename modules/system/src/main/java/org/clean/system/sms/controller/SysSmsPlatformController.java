package org.clean.system.sms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.clean.system.sms.dto.SmsPlatformDTO;
import org.clean.system.sms.dto.SmsTestDTO;
import org.clean.system.sms.service.SmsSendService;
import org.clean.system.sms.service.SysSmsPlatformService;
import org.clean.system.sms.vo.SmsPlatformVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/sms/platform")
@RequiredArgsConstructor
public class SysSmsPlatformController {

    private final SysSmsPlatformService platformService;
    private final SmsSendService smsSendService;

    @GetMapping("/list")
    @SaCheckPermission("system:sms:view")
    public R<List<SmsPlatformVO>> list() {
        return R.ok(platformService.list());
    }

    @GetMapping("/{id}")
    @SaCheckPermission("system:sms:view")
    public R<SmsPlatformVO> getById(@PathVariable Long id) {
        return R.ok(platformService.getById(id));
    }

    @PostMapping
    @SaCheckPermission("system:sms:platform:save")
    @OperateType.Log(title = "保存短信平台", operateType = OperateType.INSERT, module = "system", targetType = "smsPlatform")
    public R<Void> save(@Valid @RequestBody SmsPlatformDTO dto) {
        platformService.save(dto);
        return R.ok();
    }

    @PutMapping
    @SaCheckPermission("system:sms:platform:save")
    @OperateType.Log(title = "更新短信平台", operateType = OperateType.UPDATE, module = "system", targetType = "smsPlatform")
    public R<Void> update(@Valid @RequestBody SmsPlatformDTO dto) {
        platformService.update(dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("system:sms:platform:delete")
    @OperateType.Log(title = "删除短信平台", operateType = OperateType.DELETE, module = "system", targetType = "smsPlatform")
    public R<Void> delete(@PathVariable Long id) {
        platformService.delete(id);
        return R.ok();
    }

    @PutMapping("/{id}/default")
    @SaCheckPermission("system:sms:platform:save")
    @OperateType.Log(title = "设置默认短信平台", operateType = OperateType.UPDATE, module = "system", targetType = "smsPlatform")
    public R<Void> setDefault(@PathVariable Long id) {
        platformService.setDefault(id);
        return R.ok();
    }

    @PutMapping("/{id}/state")
    @SaCheckPermission("system:sms:platform:save")
    @OperateType.Log(title = "更新短信平台状态", operateType = OperateType.UPDATE, module = "system", targetType = "smsPlatform")
    public R<Void> updateState(@PathVariable Long id, @RequestParam Integer state) {
        platformService.updateState(id, state);
        return R.ok();
    }

    @PostMapping("/test")
    @SaCheckPermission("system:sms:platform:test")
    @OperateType.Log(title = "测试发送短信", operateType = OperateType.INSERT, module = "system", targetType = "smsPlatform")
    public R<String> test(@Valid @RequestBody SmsTestDTO dto) {
        return R.ok(smsSendService.testSend(dto));
    }
}
