package org.clean.cms.comment.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.clean.cms.comment.dto.CommentSaveDTO;
import org.clean.cms.comment.service.CommentService;
import org.clean.cms.comment.vo.CommentVO;
import org.clean.common.core.R;
import org.clean.common.log.OperateType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("cms/comment")
@RequiredArgsConstructor
@Tag(name = "评论管理")
public class CommentController {

    private final CommentService commentService;

    @GetMapping("page")
    @Operation(summary = "评论-分页查询")
    public R<Page<CommentVO>> page(Page<CommentVO> page,
                                    @RequestParam(required = false) Long articleId,
                                    @RequestParam(required = false) Integer status) {
        return R.ok(commentService.pageComment(page, articleId, status));
    }

    @PostMapping("save")
    @Operation(summary = "发表评论")
    @OperateType.Log(title = "发表评论", operateType = OperateType.INSERT, module = "cms", targetType = "comment")
    public R<?> save(@Valid @RequestBody CommentSaveDTO dto) {
        commentService.saveComment(dto);
        return R.ok("评论成功");
    }

    @PostMapping("delete/{id}")
    @SaCheckPermission("cms:comment:delete")
    @Operation(summary = "删除评论")
    @OperateType.Log(title = "删除评论", operateType = OperateType.DELETE, module = "cms", targetType = "comment")
    public R<?> delete(@PathVariable Long id) {
        commentService.deleteComment(id);
        return R.ok("删除成功");
    }

    @PostMapping("approve/{id}")
    @SaCheckPermission("cms:comment:audit")
    @Operation(summary = "审核通过")
    @OperateType.Log(title = "审核通过", operateType = OperateType.UPDATE, module = "cms", targetType = "comment")
    public R<?> approve(@PathVariable Long id) {
        commentService.approve(id);
        return R.ok("审核通过");
    }

    @PostMapping("reject/{id}")
    @SaCheckPermission("cms:comment:audit")
    @Operation(summary = "审核拒绝")
    @OperateType.Log(title = "审核拒绝", operateType = OperateType.UPDATE, module = "cms", targetType = "comment")
    public R<?> reject(@PathVariable Long id) {
        commentService.reject(id);
        return R.ok("已拒绝");
    }
}
