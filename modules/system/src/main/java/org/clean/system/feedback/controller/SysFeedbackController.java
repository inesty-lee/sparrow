package org.clean.system.feedback.controller;

import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.common.secure.AuthContextHolder;
import org.clean.system.feedback.dto.SysFeedbackSaveDTO;
import org.clean.system.feedback.service.SysFeedbackService;
import org.clean.system.feedback.vo.SysFeedbackVO;
import org.springframework.web.bind.annotation.*;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("sys/feedback")
@RequiredArgsConstructor
@Tag(name = "意见反馈")
public class SysFeedbackController {

    private final SysFeedbackService feedbackService;

    @PostMapping
    @Operation(summary = "提交反馈")
    @OperateType.Log(title = "提交反馈", operateType = OperateType.INSERT, module = "system", targetType = "feedback")
    public R<?> submit(@RequestBody @Valid SysFeedbackSaveDTO dto) {
        Long userId = AuthContextHolder.getUser().getUserId();
        feedbackService.submit(userId, dto);
        return R.ok("提交成功");
    }

    @GetMapping("page")
    @Operation(summary = "我的反馈列表")
    public R<Page<SysFeedbackVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = AuthContextHolder.getUser().getUserId();
        return R.ok(feedbackService.page(userId, pageNumber, pageSize));
    }

    @GetMapping("admin/page")
    @Operation(summary = "管理端-反馈列表")
    public R<Page<SysFeedbackVO>> adminPage(
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String type) {
        return R.ok(feedbackService.adminPage(pageNumber, pageSize, status, type));
    }

    @GetMapping("admin/{id}")
    @Operation(summary = "管理端-反馈详情")
    public R<SysFeedbackVO> detail(@PathVariable Long id) {
        return R.ok(feedbackService.detail(id));
    }

    @PostMapping("admin/{id}/reply")
    @Operation(summary = "管理端-回复反馈")
    @OperateType.Log(title = "管理端-回复反馈", operateType = OperateType.UPDATE, module = "system", targetType = "feedback")
    public R<?> reply(@PathVariable Long id, @RequestBody ReplyDTO dto) {
        Long userId = AuthContextHolder.getUser().getUserId();
        feedbackService.reply(id, userId, dto.getReply());
        return R.ok("回复成功");
    }

    @PostMapping("admin/{id}/process")
    @Operation(summary = "管理端-标记已处理")
    @OperateType.Log(title = "管理端-标记已处理", operateType = OperateType.UPDATE, module = "system", targetType = "feedback")
    public R<?> process(@PathVariable Long id) {
        feedbackService.process(id);
        return R.ok("操作成功");
    }

    public static class ReplyDTO {
        private String reply;
        public String getReply() { return reply; }
        public void setReply(String reply) { this.reply = reply; }
    }
}
