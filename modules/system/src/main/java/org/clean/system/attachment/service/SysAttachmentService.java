package org.clean.system.attachment.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.attachment.vo.AttachmentVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

public interface SysAttachmentService {

    /**
     * 上传文件
     */
    AttachmentVO upload(MultipartFile file, String bizType, Long bizId);

    /**
     * 批量上传文件
     */
    List<AttachmentVO> uploadBatch(List<MultipartFile> files, String bizType, Long bizId);

    /**
     * 下载文件
     */
    InputStream download(Long id);

    /**
     * 删除文件
     */
    void delete(Long id);

    /**
     * 批量删除文件
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据ID获取附件
     */
    AttachmentVO getById(Long id);

    /**
     * 分页查询附件
     */
    Page<AttachmentVO> page(int pageNumber, int pageSize, String bizType, String fileName);

    /**
     * 根据业务类型和业务ID查询附件
     */
    List<AttachmentVO> listByBiz(String bizType, Long bizId);
}
