package org.clean.system.wechat.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.mp.bean.comment.WxMpCommentListVo;
import org.clean.common.core.R;
import org.clean.system.wechat.service.WeChatCommentService;
import org.springframework.web.bind.annotation.*;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("/wechat/comment")
@RequiredArgsConstructor
public class WeChatCommentController {

    private final WeChatCommentService commentService;

    @GetMapping("list")
    @SaCheckPermission("system:wechat:comment:list")
    public R<WxMpCommentListVo> list(@RequestParam Long accountId,
                                     @RequestParam String articleId,
                                     @RequestParam(defaultValue = "0") Integer begin,
                                     @RequestParam(defaultValue = "50") Integer count,
                                     @RequestParam(defaultValue = "0") Integer type) {
        return R.ok(commentService.list(accountId, articleId, begin, count, type));
    }

    @DeleteMapping("delete")
    @SaCheckPermission("system:wechat:comment:manage")
    @OperateType.Log(title = "删除微信评论", operateType = OperateType.DELETE, module = "system", targetType = "wechatComment")
    public R<?> delete(@RequestParam Long accountId,
                       @RequestParam String articleId,
                       @RequestParam Long userCommentId) {
        commentService.delete(accountId, articleId, userCommentId);
        return R.ok();
    }

    @PostMapping("reply")
    @SaCheckPermission("system:wechat:comment:manage")
    @OperateType.Log(title = "回复微信评论", operateType = OperateType.UPDATE, module = "system", targetType = "wechatComment")
    public R<?> reply(@RequestParam Long accountId,
                      @RequestParam String articleId,
                      @RequestParam Long userCommentId,
                      @RequestParam String content) {
        commentService.reply(accountId, articleId, userCommentId, content);
        return R.ok();
    }

    @PostMapping("replyDelete")
    @SaCheckPermission("system:wechat:comment:manage")
    @OperateType.Log(title = "删除回复", operateType = OperateType.UPDATE, module = "system", targetType = "wechatComment")
    public R<?> replyDelete(@RequestParam Long accountId,
                            @RequestParam String articleId,
                            @RequestParam Long userCommentId) {
        commentService.deleteReply(accountId, articleId, userCommentId);
        return R.ok();
    }

    @PostMapping("markElect")
    @SaCheckPermission("system:wechat:comment:manage")
    @OperateType.Log(title = "设为精选", operateType = OperateType.UPDATE, module = "system", targetType = "wechatComment")
    public R<?> markElect(@RequestParam Long accountId,
                          @RequestParam String articleId,
                          @RequestParam Long userCommentId) {
        commentService.markElect(accountId, articleId, userCommentId);
        return R.ok();
    }

    @PostMapping("unmarkElect")
    @SaCheckPermission("system:wechat:comment:manage")
    @OperateType.Log(title = "取消精选", operateType = OperateType.UPDATE, module = "system", targetType = "wechatComment")
    public R<?> unmarkElect(@RequestParam Long accountId,
                            @RequestParam String articleId,
                            @RequestParam Long userCommentId) {
        commentService.unmarkElect(accountId, articleId, userCommentId);
        return R.ok();
    }

    @PostMapping("open")
    @SaCheckPermission("system:wechat:comment:manage")
    @OperateType.Log(title = "开启评论", operateType = OperateType.UPDATE, module = "system", targetType = "wechatComment")
    public R<?> open(@RequestParam Long accountId, @RequestParam String articleId) {
        commentService.open(accountId, articleId);
        return R.ok();
    }

    @PostMapping("close")
    @SaCheckPermission("system:wechat:comment:manage")
    @OperateType.Log(title = "关闭评论", operateType = OperateType.UPDATE, module = "system", targetType = "wechatComment")
    public R<?> close(@RequestParam Long accountId, @RequestParam String articleId) {
        commentService.close(accountId, articleId);
        return R.ok();
    }
}
