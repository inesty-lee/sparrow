package org.clean.system.sms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.sms.dto.SmsLogQueryDTO;
import org.clean.system.sms.service.SysSmsLogService;
import org.clean.system.sms.vo.SmsLogVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/system/sms/log")
@RequiredArgsConstructor
public class SysSmsLogController {

    private final SysSmsLogService logService;

    @GetMapping("/page")
    @SaCheckPermission("system:sms:log:view")
    public R<Page<SmsLogVO>> page(SmsLogQueryDTO query) {
        return R.ok(logService.page(query));
    }
}
