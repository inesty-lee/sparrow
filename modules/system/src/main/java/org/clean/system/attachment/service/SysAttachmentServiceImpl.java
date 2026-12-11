package org.clean.system.attachment.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.enums.DataDeleteEnum;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.TenantContextHolder;
import org.clean.system.attachment.entity.SysAttachment;
import org.clean.system.attachment.mapper.SysAttachmentMapper;
import org.clean.system.attachment.storage.StorageFactory;
import org.clean.system.attachment.storage.StorageStrategy;
import org.clean.system.attachment.vo.AttachmentVO;
import org.clean.system.config.service.SysConfigService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysAttachmentServiceImpl implements SysAttachmentService {

    private final SysAttachmentMapper attachmentMapper;
    private final StorageFactory storageFactory;
    private final SysConfigService sysConfigService;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    /** 允许上传的扩展名配置键（系统参数页可维护） */
    public static final String ALLOWED_EXT_CONFIG_KEY = "sys.attachment.allowedExtensions";

    /** 默认白名单：常用文档/图片/压缩包/音视频；不含可执行脚本与 SVG（SVG 可内嵌脚本） */
    private static final String DEFAULT_ALLOWED_EXT =
            "jpg,jpeg,png,gif,webp,bmp,pdf,doc,docx,xls,xlsx,ppt,pptx,txt,csv,zip,rar,7z,mp4,mp3,wav";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AttachmentVO upload(MultipartFile file, String bizType, Long bizId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        String originalFilename = file.getOriginalFilename();
        String fileExt = getFileExt(originalFilename);
        validateFileType(fileExt);

        try {
            StorageStrategy strategy = storageFactory.getStrategy();

            // 生成文件Key
            String fileKey = generateFileKey(bizType, fileExt);
            
            // 上传文件
            String url = strategy.upload(file.getInputStream(), fileKey, file.getContentType());
            
            // 保存附件记录
            SysAttachment attachment = new SysAttachment();
            attachment.setTenantId(TenantContextHolder.getTenantId());
            attachment.setFileName(originalFilename);
            attachment.setFileKey(fileKey);
            attachment.setFileSize(file.getSize());
            attachment.setFileType(file.getContentType());
            attachment.setFileExt(fileExt);
            attachment.setStorageType(strategy.getStorageType());
            attachment.setUrl(url);
            attachment.setBizType(bizType);
            attachment.setBizId(bizId);

            attachment.setDeleted(DataDeleteEnum.NO);
            attachmentMapper.insert(attachment);
            
            log.info("文件上传成功: id={}, fileName={}", attachment.getId(), originalFilename);
            return toVO(attachment);
            
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<AttachmentVO> uploadBatch(List<MultipartFile> files, String bizType, Long bizId) {
        List<AttachmentVO> result = new ArrayList<>();
        for (MultipartFile file : files) {
            result.add(upload(file, bizType, bizId));
        }
        return result;
    }

    @Override
    public InputStream download(Long id) {
        SysAttachment attachment = attachmentMapper.selectOneById(id);
        if (attachment == null) {
            throw new BusinessException("附件不存在");
        }
        
        StorageStrategy strategy = storageFactory.getStrategy(attachment.getStorageType());
        return strategy.download(attachment.getFileKey());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysAttachment attachment = attachmentMapper.selectOneById(id);
        if (attachment == null) {
            return;
        }
        
        // 删除文件
        StorageStrategy strategy = storageFactory.getStrategy(attachment.getStorageType());
        strategy.delete(attachment.getFileKey());
        
        // 删除记录
        attachmentMapper.deleteById(id);
        log.info("附件删除成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<Long> ids) {
        for (Long id : ids) {
            delete(id);
        }
    }

    @Override
    public AttachmentVO getById(Long id) {
        SysAttachment attachment = attachmentMapper.selectOneById(id);
        return attachment != null ? toVO(attachment) : null;
    }

    @Override
    public Page<AttachmentVO> page(int pageNumber, int pageSize, String bizType, String fileName) {
        QueryWrapper wrapper = QueryWrapper.create()
                .eq(SysAttachment::getDeleted, DataDeleteEnum.NO);
        
        if (StringUtils.hasText(bizType)) {
            wrapper.and(SysAttachment::getBizType).eq(bizType);
        }
        if (StringUtils.hasText(fileName)) {
            wrapper.and(SysAttachment::getFileName).like(fileName);
        }
        
        wrapper.orderBy(SysAttachment::getCreateTime, false);
        
        Page<SysAttachment> page = attachmentMapper.paginate(new Page<>(pageNumber, pageSize), wrapper);
        
        Page<AttachmentVO> voPage = new Page<>();
        voPage.setPageNumber(page.getPageNumber());
        voPage.setPageSize(page.getPageSize());
        voPage.setTotalPage(page.getTotalPage());
        voPage.setTotalRow(page.getTotalRow());
        voPage.setRecords(page.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        
        return voPage;
    }

    @Override
    public List<AttachmentVO> listByBiz(String bizType, Long bizId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .eq(SysAttachment::getDeleted, DataDeleteEnum.NO)
                .eq(SysAttachment::getBizType, bizType)
                .eq(SysAttachment::getBizId, bizId)
                .orderBy(SysAttachment::getCreateTime, false);
        
        return attachmentMapper.selectListByQuery(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    private String generateFileKey(String bizType, String fileExt) {
        String datePath = LocalDate.now().format(DATE_FORMAT);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        
        if (StringUtils.hasText(bizType)) {
            return bizType + "/" + datePath + "/" + uuid + "." + fileExt;
        }
        return "default/" + datePath + "/" + uuid + "." + fileExt;
    }

    private String getFileExt(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 扩展名白名单校验：白名单可在「系统参数」中通过
     * {@link #ALLOWED_EXT_CONFIG_KEY} 动态维护，防止上传可执行脚本 / SVG 等危险类型。
     */
    private void validateFileType(String fileExt) {
        if (!StringUtils.hasText(fileExt)) {
            throw new BusinessException("文件缺少扩展名，无法上传");
        }
        String allowed = sysConfigService.getValue(ALLOWED_EXT_CONFIG_KEY, DEFAULT_ALLOWED_EXT);
        Set<String> allowedSet = Arrays.stream(allowed.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
        if (!allowedSet.contains(fileExt)) {
            log.warn("文件上传被拒绝：扩展名 .{} 不在白名单内", fileExt);
            throw new BusinessException("不支持的文件类型：." + fileExt);
        }
    }

    private AttachmentVO toVO(SysAttachment attachment) {
        AttachmentVO vo = new AttachmentVO();
        vo.setId(attachment.getId());
        vo.setFileName(attachment.getFileName());
        vo.setFileKey(attachment.getFileKey());
        vo.setFileSize(attachment.getFileSize());
        vo.setFileType(attachment.getFileType());
        vo.setFileExt(attachment.getFileExt());
        vo.setStorageType(attachment.getStorageType());
        vo.setUrl(attachment.getUrl());
        vo.setBizType(attachment.getBizType());
        vo.setBizId(attachment.getBizId());
        vo.setCreateTime(attachment.getCreateTime());
        vo.setFileSizeStr(formatFileSize(attachment.getFileSize()));
        return vo;
    }

    private String formatFileSize(Long size) {
        if (size == null || size <= 0) {
            return "0 B";
        }
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int unitIndex = 0;
        double sizeD = size;
        while (sizeD >= 1024 && unitIndex < units.length - 1) {
            sizeD /= 1024;
            unitIndex++;
        }
        return String.format("%.2f %s", sizeD, units[unitIndex]);
    }
}
