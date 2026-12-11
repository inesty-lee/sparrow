package org.clean.system.attachment.util;

import org.clean.system.attachment.entity.SysAttachment;
import org.clean.system.attachment.mapper.SysAttachmentMapper;
import org.clean.system.attachment.vo.AttachmentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 附件业务工具：处理"业务表两个字段存附件"的常见模式。
 *
 * <p>典型用法（业务表存两个字段）：
 * <pre>
 * // 保存：前端 scUpload 多文件组件提交的 value 就是逗号分隔串（若按 ID 存则先 parseIds 校验）
 * bizEntity.setFileIds(attachmentHelper.joinIds(frontendIds));
 * bizEntity.setFileUrls(attachmentHelper.joinUrls(frontendIds));   // 可选冗余存 URL
 *
 * // 回显：ID 串 → 附件详情列表（url/fileName 等，按 ID 顺序返回给前端渲染）
 * bizVO.setAttachments(attachmentHelper.listByIds(bizEntity.getFileIds()));
 * </pre>
 *
 * <p>约定：ID 串为逗号分隔的附件ID（sys_attachment.id）；解析时跳过空段与非数字段，
 * 查询不到的附件跳过，顺序与传入 ID 顺序一致（前端回显顺序敏感）。
 */
@Component
@RequiredArgsConstructor
public class AttachmentHelper {

    private final SysAttachmentMapper attachmentMapper;

    /**
     * 逗号分隔 ID 串 → List&lt;Long&gt;（null/空白返回空列表；非数字段跳过）
     */
    public List<Long> parseIds(String idsStr) {
        List<Long> ids = new ArrayList<>();
        if (idsStr == null || idsStr.isBlank()) {
            return ids;
        }
        for (String segment : idsStr.split(",")) {
            String s = segment.trim();
            if (s.isEmpty()) {
                continue;
            }
            try {
                ids.add(Long.parseLong(s));
            } catch (NumberFormatException ignored) {
                // 跳过非法段
            }
        }
        return ids;
    }

    /**
     * List&lt;Long&gt; → 逗号分隔 ID 串（业务表保存用；null/空返回空串）
     */
    public String joinIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        return ids.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(","));
    }

    /**
     * ID 串 → 附件详情列表（回显用）。
     * 保持 ID 串的顺序（前端回显顺序敏感），查询不到的附件跳过。
     */
    public List<AttachmentVO> listByIds(String idsStr) {
        List<Long> ids = parseIds(idsStr);
        if (ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<SysAttachment> attachments = attachmentMapper.selectListByIds(ids);
        Map<Long, SysAttachment> byId = attachments.stream()
                .collect(Collectors.toMap(SysAttachment::getId, a -> a, (a, b) -> a));

        List<AttachmentVO> result = new ArrayList<>();
        for (Long id : ids) {
            SysAttachment attachment = byId.get(id);
            if (attachment != null) {
                result.add(toVO(attachment));
            }
        }
        return result;
    }

    /**
     * ID 串 → 附件 URL 列表（回显用）
     */
    public List<String> listUrls(String idsStr) {
        return listByIds(idsStr).stream()
                .map(AttachmentVO::getUrl)
                .filter(url -> url != null && !url.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * ID 串 → 逗号分隔 URL 串（业务表第二字段冗余保存用）
     */
    public String joinUrls(String idsStr) {
        return String.join(",", listUrls(idsStr));
    }

    /**
     * ID 串 → 逗号分隔文件名串（展示用）
     */
    public String joinNames(String idsStr) {
        return listByIds(idsStr).stream()
                .map(AttachmentVO::getFileName)
                .filter(name -> name != null && !name.isEmpty())
                .collect(Collectors.joining(","));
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
        return vo;
    }
}
