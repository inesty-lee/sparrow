package org.clean.system.log;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.log.SysLogDTO;
import org.clean.common.utils.BeanExUtils;
import org.clean.system.log.dto.SysLogQueryDTO;
import org.clean.system.log.entity.SysLog;
import org.clean.system.log.mapper.SysLogMapper;
import org.clean.system.log.service.SysOperLogService;
import org.clean.system.log.vo.SysLogVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.clean.system.log.entity.table.SysLogTableDef.SYS_LOG;

/**
 * 日志管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysOperLogServiceImpl implements SysOperLogService {

    private final SysLogMapper sysLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveLog(SysLogDTO sysLog) {
        BeanExUtils.convertOpt(sysLog, SysLog.create()).ifPresent(logEntity -> {
            logEntity.setCreateTime(LocalDateTime.now());
            logEntity.save();
        });
    }

    @Override
    public Page<SysLogVO> pageLog(SysLogQueryDTO queryDTO) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .where(SYS_LOG.OPERATOR_ID.eq(queryDTO.getOperatorId(), queryDTO.getOperatorId() != null))
                .and(SYS_LOG.OPERATOR.like(queryDTO.getOperator(), StringUtils.hasText(queryDTO.getOperator())))
                .and(SYS_LOG.LOG_TYPE.eq(queryDTO.getLogType(), StringUtils.hasText(queryDTO.getLogType())))
                .and(SYS_LOG.OPERATE_TYPE.eq(queryDTO.getOperateType(), queryDTO.getOperateType() != null))
                .and(SYS_LOG.TITLE.like(queryDTO.getTitle(), StringUtils.hasText(queryDTO.getTitle())))
                .and(SYS_LOG.REQUEST_URI.like(queryDTO.getRequestUri(), StringUtils.hasText(queryDTO.getRequestUri())))
                .and(SYS_LOG.REQUEST_METHOD.eq(queryDTO.getRequestMethod(), StringUtils.hasText(queryDTO.getRequestMethod())))
                .and(SYS_LOG.REQUEST_STATE.eq(queryDTO.getRequestState(), queryDTO.getRequestState() != null))
                .and(SYS_LOG.REMOTE_ADDR.like(queryDTO.getRemoteAddr(), StringUtils.hasText(queryDTO.getRemoteAddr())))
                .and(SYS_LOG.TARGET_ID.like(queryDTO.getTargetId(), StringUtils.hasText(queryDTO.getTargetId())));

        // 模块查询：兼容历史日志（老数据 module_name 只有模块，目标类型单独存在 target_type）
        if (StringUtils.hasText(queryDTO.getModuleName())) {
            String moduleName = queryDTO.getModuleName().trim();
            int dashIndex = moduleName.indexOf('-');
            if (dashIndex > 0) {
                String module = moduleName.substring(0, dashIndex);
                String targetType = moduleName.substring(dashIndex + 1);
                queryWrapper.and("(module_name LIKE ? OR (module_name = ? AND target_type LIKE ?))",
                        "%" + moduleName + "%", module, "%" + targetType + "%");
            } else {
                queryWrapper.and("(module_name LIKE ? OR target_type LIKE ?)",
                        "%" + moduleName + "%", "%" + moduleName + "%");
            }
        }

        queryWrapper
                .and(SYS_LOG.CREATE_TIME.ge(queryDTO.getStartTime(), queryDTO.getStartTime() != null))
                .and(SYS_LOG.CREATE_TIME.le(queryDTO.getEndTime(), queryDTO.getEndTime() != null))
                .orderBy(SYS_LOG.CREATE_TIME.desc());

        Page<SysLog> page = sysLogMapper.paginate(
                queryDTO.getPageNumber(),
                queryDTO.getPageSize(),
                queryWrapper
        );

        // 转换为VO并设置类型名称
        List<SysLogVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        Page<SysLogVO> voPage = new Page<>();
        voPage.setRecords(voList);
        voPage.setPageNumber(page.getPageNumber());
        voPage.setPageSize(page.getPageSize());
        voPage.setTotalRow(page.getTotalRow());
        voPage.setTotalPage(page.getTotalPage());

        return voPage;
    }

    @Override
    public SysLogVO getLogById(Long id) {
        SysLog sysLog = sysLogMapper.selectOneById(id);
        return sysLog != null ? convertToVO(sysLog) : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteLogs(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return false;
        }
        int count = sysLogMapper.deleteBatchByIds(Arrays.asList(ids));
        return count > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearLogs(Integer days) {
        if (days == null || days < 0) {
            days = 30; // 默认保疐30天
        }
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(days);
        QueryWrapper queryWrapper = QueryWrapper.create()
                .where(SYS_LOG.CREATE_TIME.lt(cutoffTime));
        int count = sysLogMapper.deleteByQuery(queryWrapper);
        log.info("清空日志成功，删除了{}条记录", count);
        return count >= 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearLogsByType(String logType, Integer days) {
        if (days == null || days < 0) {
            days = 30; // 默认保疐30天
        }
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(days);
        QueryWrapper queryWrapper = QueryWrapper.create()
                .where(SYS_LOG.LOG_TYPE.eq(logType))
                .and(SYS_LOG.CREATE_TIME.lt(cutoffTime));
        int count = sysLogMapper.deleteByQuery(queryWrapper);
        log.info("清空{}日志成功，删除了{}条记录", "0".equals(logType) ? "操作" : "登录", count);
        return count >= 0;
    }

    /**
     * 将SysLog实体转换为SysLogVO
     */
    private SysLogVO convertToVO(SysLog sysLog) {
        SysLogVO vo = new SysLogVO();
        vo.setId(sysLog.getId());
        vo.setOperatorId(sysLog.getOperatorId());
        vo.setOperator(sysLog.getOperator());
        vo.setLogType(sysLog.getLogType());
        vo.setOperateType(sysLog.getOperateType());
        vo.setTitle(sysLog.getTitle());
        vo.setRemoteAddr(sysLog.getRemoteAddr());
        vo.setUserAgent(sysLog.getUserAgent());
        vo.setRequestUri(sysLog.getRequestUri());
        vo.setRequestMethod(sysLog.getRequestMethod());
        vo.setCostTime(sysLog.getCostTime());
        vo.setRequestState(sysLog.getRequestState());
        vo.setException(sysLog.getException());
        vo.setCreateTime(sysLog.getCreateTime());
        
        // 新增字段映射
        vo.setRequestParams(sysLog.getRequestParams());
        vo.setBeforeParams(sysLog.getBeforeParams());
        vo.setAfterParams(sysLog.getAfterParams());
        vo.setResponseResult(sysLog.getResponseResult());
        vo.setTargetType(sysLog.getTargetType());
        vo.setTargetId(sysLog.getTargetId());
        vo.setAttachmentId(sysLog.getAttachmentId());
        vo.setModuleName(sysLog.getModuleName());
        vo.setClassName(sysLog.getClassName());
        vo.setMethodName(sysLog.getMethodName());

        // 设置类型名称
        vo.setLogTypeName();
        vo.setOperateTypeName();
        vo.setRequestStateName();

        return vo;
    }
}
