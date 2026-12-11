package org.clean.system.wechat.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.wechat.dto.WeChatArticleSaveDTO;
import org.clean.system.wechat.entity.SysWechatMaterial;
import org.clean.system.wechat.service.WeChatArticleService;
import org.clean.system.wechat.vo.WeChatDraftPageVO;
import org.clean.system.wechat.vo.WeChatDraftVO;
import org.clean.system.wechat.vo.WeChatPublishResultVO;
import org.clean.system.wechat.vo.WeChatPublishedPageVO;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.clean.common.log.OperateType;

@RestController
@RequestMapping("/wechat/article")
@RequiredArgsConstructor
public class WeChatArticleController {

    private final WeChatArticleService articleService;

    @GetMapping("draft/page")
    @SaCheckPermission("system:wechat:article:list")
    public R<WeChatDraftPageVO> draftPage(@RequestParam Long accountId,
                                          @RequestParam(defaultValue = "1") Integer pageNumber,
                                          @RequestParam(defaultValue = "10") Integer pageSize) {
        return R.ok(articleService.pageDrafts(accountId, pageNumber, pageSize));
    }

    @GetMapping("draft/detail")
    @SaCheckPermission("system:wechat:article:list")
    public R<WeChatDraftVO> draftDetail(@RequestParam Long accountId, @RequestParam String mediaId) {
        return R.ok(articleService.getDraft(accountId, mediaId));
    }

    @PostMapping("draft/save")
    @SaCheckPermission("system:wechat:article:manage")
    @OperateType.Log(title = "保存草稿", operateType = OperateType.INSERT, module = "system", targetType = "wechatArticle")
    public R<String> saveDraft(@RequestBody WeChatArticleSaveDTO dto) {
        return R.ok(articleService.saveDraft(dto));
    }

    @DeleteMapping("draft/delete")
    @SaCheckPermission("system:wechat:article:manage")
    @OperateType.Log(title = "删除草稿", operateType = OperateType.DELETE, module = "system", targetType = "wechatArticle")
    public R<?> deleteDraft(@RequestParam Long accountId, @RequestParam String mediaId) {
        articleService.deleteDraft(accountId, mediaId);
        return R.ok();
    }

    @PostMapping("publish")
    @SaCheckPermission("system:wechat:article:publish")
    @OperateType.Log(title = "发布微信图文", operateType = OperateType.UPDATE, module = "system", targetType = "wechatArticle")
    public R<WeChatPublishResultVO> publish(@RequestParam Long accountId, @RequestParam String mediaId) {
        return R.ok(articleService.publish(accountId, mediaId));
    }

    @GetMapping("published/page")
    @SaCheckPermission("system:wechat:article:list")
    public R<WeChatPublishedPageVO> publishedPage(@RequestParam Long accountId,
                                                  @RequestParam(defaultValue = "1") Integer pageNumber,
                                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        return R.ok(articleService.pagePublished(accountId, pageNumber, pageSize));
    }

    @DeleteMapping("published/delete")
    @SaCheckPermission("system:wechat:article:publish")
    @OperateType.Log(title = "删除已发布", operateType = OperateType.DELETE, module = "system", targetType = "wechatArticle")
    public R<?> deletePublished(@RequestParam Long accountId, @RequestParam String articleId) {
        articleService.deletePublished(accountId, articleId);
        return R.ok();
    }

    @PostMapping("uploadImage")
    @SaCheckPermission("system:wechat:article:manage")
    @OperateType.Log(title = "上传图片", operateType = OperateType.INSERT, module = "system", targetType = "wechatArticle")
    public R<String> uploadImage(@RequestParam Long accountId, @RequestParam("file") MultipartFile file) {
        return R.ok(articleService.uploadImage(accountId, file));
    }

    @GetMapping("material/page")
    @SaCheckPermission("system:wechat:article:list")
    public R<Page<SysWechatMaterial>> materialPage(@RequestParam Long accountId,
                                                   @RequestParam(defaultValue = "1") Integer pageNumber,
                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        return R.ok(articleService.pageCoverMaterials(accountId, pageNumber, pageSize));
    }

    @PostMapping("uploadCover")
    @SaCheckPermission("system:wechat:article:manage")
    @OperateType.Log(title = "上传封面", operateType = OperateType.INSERT, module = "system", targetType = "wechatArticle")
    public R<SysWechatMaterial> uploadCover(@RequestParam Long accountId, @RequestParam("file") MultipartFile file) {
        return R.ok(articleService.uploadCover(accountId, file));
    }
}
