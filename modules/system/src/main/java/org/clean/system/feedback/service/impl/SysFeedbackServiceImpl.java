package org.clean.system.feedback.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.exception.BusinessException;
import org.clean.common.utils.BeanExUtils;
import org.clean.system.feedback.dto.SysFeedbackSaveDTO;
import org.clean.system.feedback.entity.SysFeedback;
import org.clean.system.feedback.mapper.SysFeedbackMapper;
import org.clean.system.feedback.service.SysFeedbackService;
import org.clean.system.feedback.vo.SysFeedbackVO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SysFeedbackServiceImpl implements SysFeedbackService {

    private final SysFeedbackMapper feedbackMapper;

    private static final Map<String, String> TYPE_MAP = new HashMap<>();
    static {
        TYPE_MAP.put("bug", "功能异常");
        TYPE_MAP.put("suggestion", "产品建议");
        TYPE_MAP.put("complaint", "投诉举报");
        TYPE_MAP.put("other", "其他");
    }

    @Override
    public void submit(Long userId, SysFeedbackSaveDTO dto) {
        SysFeedback feedback = BeanExUtils.convert(dto, SysFeedback.class);
        feedback.setUserId(userId);
        feedback.setStatus(0);
        if (feedback.getType() == null) {
            feedback.setType("other");
        }
        feedbackMapper.insert(feedback);
    }

    @Override
    public Page<SysFeedbackVO> page(Long userId, Integer pageNumber, Integer pageSize) {
        QueryWrapper qw = QueryWrapper.create()
                .where(SysFeedback::getUserId).eq(userId)
                .orderBy(SysFeedback::getCreateTime).desc();
        
        Page<SysFeedback> page = feedbackMapper.paginate(pageNumber, pageSize, qw);
        
        Page<SysFeedbackVO> voPage = new Page<>();
        voPage.setPageNumber(page.getPageNumber());
        voPage.setPageSize(page.getPageSize());
        voPage.setTotalRow(page.getTotalRow());
        voPage.setRecords(page.getRecords().stream().map(this::toVO).toList());
        
        return voPage;
    }

    @Override
    public Page<SysFeedbackVO> adminPage(Integer pageNumber, Integer pageSize, Integer status, String type) {
        QueryWrapper qw = QueryWrapper.create()
                .where(SysFeedback::getStatus).eq(status, status != null)
                .where(SysFeedback::getType).eq(type, type != null && !type.isEmpty())
                .orderBy(SysFeedback::getCreateTime).desc();
        
        Page<SysFeedback> page = feedbackMapper.paginate(pageNumber, pageSize, qw);
        
        Page<SysFeedbackVO> voPage = new Page<>();
        voPage.setPageNumber(page.getPageNumber());
        voPage.setPageSize(page.getPageSize());
        voPage.setTotalRow(page.getTotalRow());
        voPage.setRecords(page.getRecords().stream().map(this::toVO).toList());
        
        return voPage;
    }

    @Override
    public SysFeedbackVO detail(Long id) {
        SysFeedback feedback = feedbackMapper.selectOneById(id);
        if (feedback == null) {
            throw new BusinessException("反馈不存在");
        }
        return toVO(feedback);
    }

    @Override
    public void reply(Long id, Long userId, String reply) {
        SysFeedback feedback = feedbackMapper.selectOneById(id);
        if (feedback == null) {
            throw new BusinessException("反馈不存在");
        }
        feedback.setReply(reply);
        feedback.setReplyUserId(userId);
        feedback.setReplyTime(LocalDateTime.now());
        feedback.setStatus(1);
        feedbackMapper.update(feedback);
    }

    @Override
    public void process(Long id) {
        SysFeedback feedback = feedbackMapper.selectOneById(id);
        if (feedback == null) {
            throw new BusinessException("反馈不存在");
        }
        feedback.setStatus(1);
        feedbackMapper.update(feedback);
    }

    private SysFeedbackVO toVO(SysFeedback entity) {
        SysFeedbackVO vo = BeanExUtils.convert(entity, SysFeedbackVO.class);
        vo.setTypeText(TYPE_MAP.getOrDefault(entity.getType(), "其他"));
        vo.setStatusText(entity.getStatus() == 0 ? "待处理" : "已处理");
        if (entity.getImages() != null && !entity.getImages().isEmpty()) {
            vo.setImages(entity.getImages().split(","));
        }
        return vo;
    }
}
