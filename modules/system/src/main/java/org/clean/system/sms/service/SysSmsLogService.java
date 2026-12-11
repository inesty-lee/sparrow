package org.clean.system.sms.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.sms.dto.SmsLogQueryDTO;
import org.clean.system.sms.entity.SysSmsLog;
import org.clean.system.sms.vo.SmsLogVO;

public interface SysSmsLogService {

    Page<SmsLogVO> page(SmsLogQueryDTO query);

    void save(SysSmsLog log);
}
