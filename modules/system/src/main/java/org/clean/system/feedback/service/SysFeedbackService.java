package org.clean.system.feedback.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.feedback.dto.SysFeedbackSaveDTO;
import org.clean.system.feedback.vo.SysFeedbackVO;

public interface SysFeedbackService {

    void submit(Long userId, SysFeedbackSaveDTO dto);

    Page<SysFeedbackVO> page(Long userId, Integer pageNumber, Integer pageSize);

    Page<SysFeedbackVO> adminPage(Integer pageNumber, Integer pageSize, Integer status, String type);

    SysFeedbackVO detail(Long id);

    void reply(Long id, Long userId, String reply);

    void process(Long id);
}
