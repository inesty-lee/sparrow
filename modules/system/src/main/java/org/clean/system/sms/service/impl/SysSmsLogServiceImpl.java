package org.clean.system.sms.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.system.sms.dto.SmsLogQueryDTO;
import org.clean.system.sms.entity.SysSmsLog;
import org.clean.system.sms.mapper.SysSmsLogMapper;
import org.clean.system.sms.service.SysSmsLogService;
import org.clean.system.sms.vo.SmsLogVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysSmsLogServiceImpl implements SysSmsLogService {

    private final SysSmsLogMapper logMapper;

    @Override
    public Page<SmsLogVO> page(SmsLogQueryDTO query) {
        QueryWrapper wrapper = QueryWrapper.create();
        if (StringUtils.hasText(query.getPhone())) {
            wrapper.and(SysSmsLog::getPhone).like(query.getPhone());
        }
        if (StringUtils.hasText(query.getScene())) {
            wrapper.and(SysSmsLog::getScene).eq(query.getScene());
        }
        if (query.getStatus() != null) {
            wrapper.and(SysSmsLog::getStatus).eq(query.getStatus());
        }
        if (query.getStartTime() != null) {
            wrapper.and(SysSmsLog::getCreateTime).ge(query.getStartTime());
        }
        if (query.getEndTime() != null) {
            wrapper.and(SysSmsLog::getCreateTime).le(query.getEndTime());
        }
        wrapper.orderBy(SysSmsLog::getCreateTime, false).orderBy(SysSmsLog::getId, false);

        Page<SysSmsLog> page = logMapper.paginate(query.getPageNumber(), query.getPageSize(), wrapper);
        List<SmsLogVO> records = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());

        Page<SmsLogVO> result = new Page<>();
        result.setPageNumber(page.getPageNumber());
        result.setPageSize(page.getPageSize());
        result.setTotalRow(page.getTotalRow());
        result.setRecords(records);
        return result;
    }

    @Override
    public void save(SysSmsLog smsLog) {
        if (smsLog.getCreateTime() == null) {
            smsLog.setCreateTime(LocalDateTime.now());
        }
        logMapper.insert(smsLog);
    }

    private SmsLogVO toVO(SysSmsLog log) {
        SmsLogVO vo = new SmsLogVO();
        vo.setId(log.getId());
        vo.setScene(log.getScene());
        vo.setPhone(log.getPhone());
        vo.setPlatformId(log.getPlatformId());
        vo.setPlatformName(log.getPlatformName());
        vo.setProvider(log.getProvider());
        vo.setTemplateId(log.getTemplateId());
        vo.setTemplateCode(log.getTemplateCode());
        vo.setRequestId(log.getRequestId());
        vo.setStatus(log.getStatus());
        vo.setStatusName(Integer.valueOf(1).equals(log.getStatus()) ? "成功" : "失败");
        vo.setErrorCode(log.getErrorCode());
        vo.setErrorMessage(log.getErrorMessage());
        vo.setCostTime(log.getCostTime());
        vo.setOperatorId(log.getOperatorId());
        vo.setCreateTime(log.getCreateTime());
        return vo;
    }
}
