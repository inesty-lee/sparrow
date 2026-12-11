package org.clean.system.attachment.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.crypto.SecureUtil;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.core.R;
import org.clean.system.attachment.service.SysAttachmentService;
import org.clean.system.attachment.util.AttachmentHelper;
import org.clean.system.attachment.vo.AttachmentVO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.clean.common.log.OperateType;

@Tag(name = "附件管理")
@RestController
@RequestMapping("/attachment")
@RequiredArgsConstructor
@Slf4j
public class SysAttachmentController {

    private final SysAttachmentService attachmentService;
    private final AttachmentHelper attachmentHelper;

    /** 允许浏览器内联渲染的图片类型（位图，无脚本执行能力） */
    private static final java.util.Set<String> INLINE_SAFE_IMAGE_TYPES = java.util.Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp", "image/bmp");

    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    @OperateType.Log(title = "上传文件", operateType = OperateType.UPLOAD, module = "system", targetType = "attachment", isFileOperation = true, fileOperationType = "upload")
    public R<AttachmentVO> upload(
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "业务类型") @RequestParam(required = false) String bizType,
            @Parameter(description = "业务ID") @RequestParam(required = false) Long bizId) {
        if (file == null || file.isEmpty()) {
            return R.fail("请选择要上传的文件");
        }
        return R.ok(attachmentService.upload(file, bizType, bizId));
    }

    @Operation(summary = "批量上传文件")
    @PostMapping("/uploadBatch")
    @OperateType.Log(title = "批量上传文件", operateType = OperateType.UPLOAD, module = "system", targetType = "attachment", isFileOperation = true, fileOperationType = "upload")
    public R<List<AttachmentVO>> uploadBatch(
            @RequestParam("files") List<MultipartFile> files,
            @Parameter(description = "业务类型") @RequestParam(required = false) String bizType,
            @Parameter(description = "业务ID") @RequestParam(required = false) Long bizId) {
        return R.ok(attachmentService.uploadBatch(files, bizType, bizId));
    }

    private static final String SIGN_KEY = "attachment_sign_key_2024";

    @SaIgnore
    @Operation(summary = "下载文件")
    @GetMapping("/download/{id}")
    public void download(@PathVariable Long id, 
                         @RequestParam(required = false) String sign,
                         HttpServletResponse response) {
        // 签名验证：防止遍历攻击
        String expectSign = SecureUtil.md5(id + SIGN_KEY);
        if (sign == null || !sign.equals(expectSign)) {
            response.setStatus(403);
            return;
        }
        
        try {
            AttachmentVO attachment = attachmentService.getById(id);
            if (attachment == null) {
                response.setStatus(404);
                return;
            }

            InputStream inputStream = attachmentService.download(id);
            if (inputStream == null) {
                response.setStatus(404);
                return;
            }

            // 仅安全的位图类型内联预览；其余（含 SVG/HTML/PDF 等可携带脚本的类型）一律强制下载，
            // 避免存储型 XSS
            String fileType = attachment.getFileType();
            if (fileType != null && INLINE_SAFE_IMAGE_TYPES.contains(fileType.toLowerCase())) {
                response.setContentType(fileType);
            } else {
                String fileName = URLEncoder.encode(attachment.getFileName(), StandardCharsets.UTF_8)
                        .replace("+", "%20");
                response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
                response.setHeader(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + fileName + "\"; filename*=UTF-8''" + fileName);
            }
            
            StreamUtils.copy(inputStream, response.getOutputStream());
            inputStream.close();
            
        } catch (Exception e) {
            log.error("文件下载失败", e);
            response.setStatus(500);
        }
    }

    @Operation(summary = "删除文件")
    @DeleteMapping("/delete/{id}")
    @SaCheckPermission("system:attachment:delete")
    @OperateType.Log(title = "删除文件", operateType = OperateType.DELETE, module = "system", targetType = "attachment")
    public R<Void> delete(@PathVariable Long id) {
        attachmentService.delete(id);
        return R.ok();
    }

    @Operation(summary = "批量删除文件")
    @DeleteMapping("/deleteBatch")
    @SaCheckPermission("system:attachment:delete")
    @OperateType.Log(title = "批量删除文件", operateType = OperateType.DELETE, module = "system", targetType = "attachment")
    public R<Void> deleteBatch(@RequestBody List<Long> ids) {
        attachmentService.deleteBatch(ids);
        return R.ok();
    }

    @Operation(summary = "获取附件详情")
    @GetMapping("/detail/{id}")
    public R<AttachmentVO> detail(@PathVariable Long id) {
        return R.ok(attachmentService.getById(id));
    }

    @Operation(summary = "分页查询附件")
    @GetMapping("/page")
    public R<Page<AttachmentVO>> page(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer pageNumber,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "业务类型") @RequestParam(required = false) String bizType,
            @Parameter(description = "文件名") @RequestParam(required = false) String fileName) {
        return R.ok(attachmentService.page(pageNumber, pageSize, bizType, fileName));
    }

    @Operation(summary = "根据业务查询附件列表")
    @GetMapping("/listByBiz")
    public R<List<AttachmentVO>> listByBiz(
            @Parameter(description = "业务类型") @RequestParam String bizType,
            @Parameter(description = "业务ID") @RequestParam Long bizId) {
        return R.ok(attachmentService.listByBiz(bizType, bizId));
    }

    @Operation(summary = "按逗号分隔ID串批量查询附件（业务表附件字段回显，保持传入顺序）")
    @GetMapping("/list-by-ids")
    public R<List<AttachmentVO>> listByIds(@Parameter(description = "附件ID，逗号分隔") @RequestParam String ids) {
        return R.ok(attachmentHelper.listByIds(ids));
    }
}
