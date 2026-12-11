package org.clean.system.user.service;

import com.alibaba.fastjson2.JSON;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.common.secure.TenantContextHolder;
import org.clean.system.attachment.entity.SysAttachment;
import org.clean.system.attachment.mapper.SysAttachmentMapper;
import org.clean.system.attachment.storage.StorageFactory;
import org.clean.system.export.entity.SysExportLog;
import org.clean.system.export.enums.ExportStatusEnum;
import org.clean.system.export.mapper.SysExportLogMapper;
import org.clean.system.export.service.SysExportTemplateService;
import org.clean.system.export.util.DynamicExportUtil;
import org.clean.system.export.vo.ExportColumnConfig;
import org.clean.system.task.service.SysTaskService;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.mapper.SysUserMapper;
import org.clean.system.user.query.UserPageQuery;
import org.clean.system.user.enums.UserCategoryEnum;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserExportService {

    private final SysUserMapper userMapper;
    private final SysExportLogMapper exportLogMapper;
    private final SysAttachmentMapper attachmentMapper;
    private final StorageFactory storageFactory;
    private final SysExportTemplateService templateService;
    private final SysTaskService taskService;
    private final UserMembershipService userMembershipService;

    private static final DateTimeFormatter DATE_PATH = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    @Async("taskExecutor")
    public void exportUsersAsync(Long taskId, UserPageQuery query, Long tenantId, Long userId,
                                 String userName, List<ExportColumnConfig> columns,
                                 List<Long> accessibleUserIds) {
        TenantContextHolder.setTenantId(tenantId);

        SysExportLog exportLog = createExportLog(tenantId, userId, userName, query);

        long startTime = System.currentTimeMillis();

        try {
            log.info("开始导出用户数据，任务ID: {}, 导出日志ID: {}", taskId, exportLog.getId());

            List<SysUser> users = queryUsers(query, accessibleUserIds);
            exportLog.setRowCount(users.size());

            byte[] excelBytes = DynamicExportUtil.export(users, columns, "用户列表");

            String fileName = "用户列表_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx";

            SysAttachment attachment = uploadToAttachment(excelBytes, fileName, userId);

            updateExportLogSuccess(exportLog, attachment, System.currentTimeMillis() - startTime);

            taskService.completeExportTask(taskId, attachment.getUrl());

            log.info("用户数据导出完成，任务ID: {}, 附件ID: {}", taskId, attachment.getId());

        } catch (Exception e) {
            log.error("用户数据导出失败，任务ID: {}", taskId, e);
            updateExportLogFailed(exportLog, e.getMessage(), System.currentTimeMillis() - startTime);
            taskService.failExportTask(taskId, e.getMessage());
        } finally {
            TenantContextHolder.clear();
        }
    }

    public Long createExportTask(UserPageQuery query, Long templateId) {
        SessionUser user = AuthContextHolder.getUser();
        Long tenantId = TenantContextHolder.getTenantId();
        Long userId = user != null ? user.getUserId() : 0L;
        String userName = user != null ? user.getNickname() : "系统";

        List<ExportColumnConfig> columns = getExportColumns(templateId);
        List<Long> accessibleUserIds = userMembershipService.getAccessibleUserIds();

        Long taskId = taskService.createExportTask(
                "用户数据导出",
                "user_export",
                JSON.toJSONString(query)
        );

        exportUsersAsync(taskId, query, tenantId, userId, userName, columns, accessibleUserIds);

        return taskId;
    }

    private List<ExportColumnConfig> getExportColumns(Long templateId) {
        if (templateId != null && templateId > 0) {
            var template = templateService.getById(templateId);
            if (template != null && template.getColumnConfig() != null) {
                return template.getColumnConfig();
            }
        }
        Long userId = getCurrentUserId();
        var defaultTemplate = templateService.getDefaultTemplate("user", userId);
        if (defaultTemplate != null && defaultTemplate.getColumnConfig() != null) {
            return defaultTemplate.getColumnConfig();
        }
        return getDefaultColumns();
    }

    private List<ExportColumnConfig> getDefaultColumns() {
        return templateService.getAvailableColumns("user");
    }

    private SysExportLog createExportLog(Long tenantId, Long userId, String userName, UserPageQuery query) {
        SysExportLog exportLog = new SysExportLog();
        exportLog.setTenantId(tenantId);
        exportLog.setExportType("user");
        exportLog.setExportName("用户数据导出");
        exportLog.setQueryParams(JSON.toJSONString(query));
        exportLog.setStatus(ExportStatusEnum.RUNNING.getCode());
        exportLog.setExporterId(userId);
        exportLog.setExporterName(userName);
        exportLog.setCreateTime(LocalDateTime.now());
        exportLogMapper.insert(exportLog);
        return exportLog;
    }

    private void updateExportLogSuccess(SysExportLog exportLog, SysAttachment attachment, long costTime) {
        exportLog.setAttachmentId(attachment.getId());
        exportLog.setFileName(attachment.getFileName());
        exportLog.setFileSize(attachment.getFileSize());
        exportLog.setStatus(ExportStatusEnum.SUCCESS.getCode());
        exportLog.setCostTime((int) costTime);
        exportLog.setFinishTime(LocalDateTime.now());
        exportLogMapper.update(exportLog);
    }

    private void updateExportLogFailed(SysExportLog exportLog, String errorMsg, long costTime) {
        exportLog.setStatus(ExportStatusEnum.FAILED.getCode());
        exportLog.setErrorMsg(errorMsg);
        exportLog.setCostTime((int) costTime);
        exportLog.setFinishTime(LocalDateTime.now());
        exportLogMapper.update(exportLog);
    }

    private List<SysUser> queryUsers(UserPageQuery query, List<Long> accessibleUserIds) {
        QueryWrapper wrapper = QueryWrapper.create();
        if (StringUtils.hasText(query.getUsername())) {
            wrapper.and(SysUser::getUsername).like(query.getUsername());
        }
        if (StringUtils.hasText(query.getNickname())) {
            wrapper.and(SysUser::getNickname).like(query.getNickname());
        }
        if (StringUtils.hasText(query.getPhone())) {
            wrapper.and(SysUser::getPhone).like(query.getPhone());
        }
        if (query.getState() != null) {
            wrapper.and(SysUser::getState).eq(query.getState());
        }
        if (StringUtils.hasText(query.getUserCategory())) {
            UserCategoryEnum category = UserCategoryEnum.fromCode(query.getUserCategory());
            if (category != null) {
                wrapper.and(SysUser::getUserCategory).eq(category);
            }
        } else {
            wrapper.and(SysUser::getUserCategory).ne(UserCategoryEnum.C);
        }
        if (accessibleUserIds != null) {
            if (accessibleUserIds.isEmpty()) {
                wrapper.and(SysUser::getId).eq(-1L);
            } else {
                wrapper.and(SysUser::getId).in(accessibleUserIds);
            }
        }
        wrapper.orderBy(SysUser::getCreateTime, false);
        return userMapper.selectListByQuery(wrapper);
    }

    private SysAttachment uploadToAttachment(byte[] bytes, String fileName, Long userId) {
        try {
            String fileKey = generateFileKey("export", "xlsx");
            String url = storageFactory.getStrategy().upload(
                    new ByteArrayInputStream(bytes),
                    fileKey,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            );

            SysAttachment attachment = new SysAttachment();
            attachment.setTenantId(TenantContextHolder.getTenantId());
            attachment.setFileName(fileName);
            attachment.setFileKey(fileKey);
            attachment.setFileSize((long) bytes.length);
            attachment.setFileType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            attachment.setFileExt("xlsx");
            attachment.setStorageType(storageFactory.getStrategy().getStorageType());
            attachment.setUrl(url);
            attachment.setBizType("export");
            attachment.setBizId(userId);
            attachmentMapper.insert(attachment);

            return attachment;
        } catch (Exception e) {
            log.error("上传导出文件到附件服务失败", e);
            throw new RuntimeException("上传导出文件失败: " + e.getMessage());
        }
    }

    private String generateFileKey(String bizType, String fileExt) {
        String datePath = LocalDateTime.now().format(DATE_PATH);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return bizType + "/" + datePath + "/" + uuid + "." + fileExt;
    }

    private Long getCurrentUserId() {
        SessionUser user = AuthContextHolder.getUser();
        return user != null ? user.getUserId() : 0L;
    }
}
