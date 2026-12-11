package org.clean.system.wechat.service;

import com.alibaba.fastjson2.JSONObject;
import com.mybatisflex.core.paginate.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.mp.bean.draft.WxMpAddDraft;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftArticles;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftInfo;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftItem;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftList;
import me.chanjar.weixin.mp.bean.draft.WxMpUpdateDraft;
import me.chanjar.weixin.mp.bean.freepublish.WxMpFreePublishArticles;
import me.chanjar.weixin.mp.bean.freepublish.WxMpFreePublishInfo;
import me.chanjar.weixin.mp.bean.freepublish.WxMpFreePublishItem;
import me.chanjar.weixin.mp.bean.freepublish.WxMpFreePublishList;
import me.chanjar.weixin.mp.bean.freepublish.WxMpFreePublishStatus;
import org.clean.common.exception.BusinessException;
import org.clean.system.wechat.dto.WeChatArticleSaveDTO;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.entity.SysWechatMaterial;
import org.clean.system.wechat.entity.SysWechatPublishRecord;
import org.clean.system.wechat.mapper.SysWechatPublishRecordMapper;
import org.clean.system.wechat.vo.WeChatDraftPageVO;
import org.clean.system.wechat.vo.WeChatDraftVO;
import org.clean.system.wechat.vo.WeChatPublishResultVO;
import org.clean.system.wechat.vo.WeChatPublishedPageVO;
import org.clean.system.wechat.vo.WeChatPublishedVO;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeChatArticleService {

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final WeChatAccountService accountService;
    private final WeChatApiClient apiClient;
    private final WeChatMaterialService materialService;
    private final SysWechatPublishRecordMapper publishRecordMapper;

    public WeChatDraftPageVO pageDrafts(Long accountId, Integer pageNumber, Integer pageSize) {
        SysWechatAccount account = accountService.getById(accountId);
        int size = pageSize == null || pageSize <= 0 ? 10 : pageSize;
        int page = pageNumber == null || pageNumber <= 0 ? 1 : pageNumber;
        WxMpDraftList list = apiClient.listDrafts(account, (page - 1) * size, size);
        WeChatDraftPageVO result = new WeChatDraftPageVO();
        result.setTotal(list.getTotalCount() == null ? 0 : list.getTotalCount());
        List<WeChatDraftVO> items = new ArrayList<>();
        if (!CollectionUtils.isEmpty(list.getItems())) {
            for (WxMpDraftItem item : list.getItems()) {
                WeChatDraftVO vo = new WeChatDraftVO();
                vo.setMediaId(item.getMediaId());
                vo.setUpdateTime(formatEpoch(item.getUpdateTime()));
                WxMpDraftArticles article = firstDraftArticle(item.getContent());
                if (article != null) {
                    fillDraftBrief(vo, article);
                }
                items.add(vo);
            }
        }
        result.setItems(items);
        return result;
    }

    public WeChatDraftVO getDraft(Long accountId, String mediaId) {
        SysWechatAccount account = accountService.getById(accountId);
        WxMpDraftInfo info = apiClient.getDraft(account, mediaId);
        WeChatDraftVO vo = new WeChatDraftVO();
        vo.setMediaId(mediaId);
        WxMpDraftArticles article = firstDraftArticle(info);
        if (article != null) {
            fillDraftBrief(vo, article);
            vo.setContent(article.getContent());
            vo.setContentSourceUrl(article.getContentSourceUrl());
            vo.setThumbMediaId(article.getThumbMediaId());
            vo.setShowCoverPic(article.getShowCoverPic());
            vo.setNeedOpenComment(article.getNeedOpenComment());
            vo.setOnlyFansCanComment(article.getOnlyFansCanComment());
        }
        return vo;
    }

    public String saveDraft(WeChatArticleSaveDTO dto) {
        if (dto.getAccountId() == null) {
            throw new BusinessException("请选择微信应用");
        }
        if (!StringUtils.hasText(dto.getTitle())) {
            throw new BusinessException("图文标题不能为空");
        }
        if (!StringUtils.hasText(dto.getContent())) {
            throw new BusinessException("图文内容不能为空");
        }
        if (!StringUtils.hasText(dto.getThumbMediaId())) {
            throw new BusinessException("请选择封面图片");
        }
        SysWechatAccount account = accountService.getById(dto.getAccountId());
        WxMpDraftArticles article = WxMpDraftArticles.builder()
                .title(dto.getTitle())
                .author(dto.getAuthor())
                .digest(dto.getDigest())
                .content(dto.getContent())
                .contentSourceUrl(dto.getContentSourceUrl())
                .thumbMediaId(dto.getThumbMediaId())
                .showCoverPic(dto.getShowCoverPic() == null ? 1 : dto.getShowCoverPic())
                .needOpenComment(dto.getNeedOpenComment() == null ? 0 : dto.getNeedOpenComment())
                .onlyFansCanComment(dto.getOnlyFansCanComment() == null ? 0 : dto.getOnlyFansCanComment())
                .build();
        if (!StringUtils.hasText(dto.getMediaId())) {
            WxMpAddDraft addDraft = WxMpAddDraft.builder()
                    .articles(List.of(article))
                    .build();
            return apiClient.addDraft(account, addDraft);
        }
        WxMpUpdateDraft updateDraft = WxMpUpdateDraft.builder()
                .mediaId(dto.getMediaId())
                .index(0)
                .articles(article)
                .build();
        apiClient.updateDraft(account, updateDraft);
        return dto.getMediaId();
    }

    public void deleteDraft(Long accountId, String mediaId) {
        apiClient.deleteDraft(accountService.getById(accountId), mediaId);
    }

    public WeChatPublishResultVO publish(Long accountId, String mediaId) {
        SysWechatAccount account = accountService.getById(accountId);
        JSONObject submit = apiClient.submitPublish(account, mediaId);
        String publishId = submit.getString("publish_id");
        String msgDataId = submit.getString("msg_data_id");
        if (!StringUtils.hasText(publishId)) {
            throw new BusinessException("提交发布失败，未返回 publish_id");
        }
        SysWechatPublishRecord record = new SysWechatPublishRecord();
        record.setAccountId(accountId);
        record.setPublishId(publishId);
        record.setMsgDataId(msgDataId);
        record.setPublishStatus(1);
        // 乐观锁更新必须携带版本号
        record.setVersion(0L);
        publishRecordMapper.insert(record);

        WxMpFreePublishStatus status = null;
        for (int i = 0; i < 20; i++) {
            status = apiClient.getPublishStatus(account, publishId);
            if (status.getPublish_status() == null || status.getPublish_status() != 1) {
                break;
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new BusinessException("发布等待被中断");
            }
        }
        if (status == null || status.getPublish_status() == null) {
            throw new BusinessException("发布状态未知，请稍后到已发布列表查看");
        }
        record.setPublishStatus(status.getPublish_status());
        if (status.getPublish_status() != 0) {
            publishRecordMapper.update(record);
            throw new BusinessException("发布未成功: " + publishStatusText(status.getPublish_status()));
        }
        record.setArticleId(status.getArticle_id());
        record.setTitle(fetchPublishedTitle(account, status.getArticle_id()));
        publishRecordMapper.update(record);

        WeChatPublishResultVO result = new WeChatPublishResultVO();
        result.setPublishId(publishId);
        result.setMsgDataId(msgDataId);
        result.setArticleId(status.getArticle_id());
        result.setPublishStatus(status.getPublish_status());
        if (status.getArticle_detail() != null && status.getArticle_detail().getItem() != null) {
            status.getArticle_detail().getItem().forEach(item -> {
                if (StringUtils.hasText(item.getArticle_url())) {
                    result.getArticleUrls().add(item.getArticle_url());
                }
            });
        }
        return result;
    }

    private String fetchPublishedTitle(SysWechatAccount account, String articleId) {
        if (!StringUtils.hasText(articleId)) {
            return null;
        }
        try {
            WxMpFreePublishInfo info = apiClient.getPublishedArticle(account, articleId);
            if (info != null && !CollectionUtils.isEmpty(info.getNewsItem())) {
                return info.getNewsItem().get(0).getTitle();
            }
        } catch (Exception e) {
            log.warn("获取已发布文章标题失败, articleId={}", articleId, e);
        }
        return null;
    }

    public WeChatPublishedPageVO pagePublished(Long accountId, Integer pageNumber, Integer pageSize) {
        SysWechatAccount account = accountService.getById(accountId);
        int size = pageSize == null || pageSize <= 0 ? 10 : pageSize;
        int page = pageNumber == null || pageNumber <= 0 ? 1 : pageNumber;
        WxMpFreePublishList list = apiClient.listPublished(account, (page - 1) * size, size);
        WeChatPublishedPageVO result = new WeChatPublishedPageVO();
        result.setTotal(list.getTotalCount() == null ? 0 : list.getTotalCount());
        List<WeChatPublishedVO> items = new ArrayList<>();
        if (!CollectionUtils.isEmpty(list.getItems())) {
            for (WxMpFreePublishItem item : list.getItems()) {
                WeChatPublishedVO vo = new WeChatPublishedVO();
                vo.setArticleId(item.getArticleId());
                vo.setUpdateTime(formatUpdateTime(item.getUpdateTime()));
                WxMpFreePublishArticles article = firstPublishedArticle(item);
                if (article != null) {
                    vo.setTitle(article.getTitle());
                    vo.setDigest(article.getDigest());
                    vo.setUrl(article.getUrl());
                    vo.setThumbUrl(article.getThumbUrl());
                }
                items.add(vo);
            }
        }
        result.setItems(items);
        return result;
    }

    public void deletePublished(Long accountId, String articleId) {
        apiClient.deletePublished(accountService.getById(accountId), articleId);
    }

    public String uploadImage(Long accountId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择图片");
        }
        try {
            SysWechatAccount account = accountService.getById(accountId);
            return apiClient.uploadArticleImage(account, file.getBytes(), file.getOriginalFilename());
        } catch (IOException e) {
            throw new BusinessException("读取图片失败");
        }
    }

    public Page<SysWechatMaterial> pageCoverMaterials(Long accountId, Integer pageNumber, Integer pageSize) {
        return materialService.page(pageNumber, pageSize, accountId, "image");
    }

    public SysWechatMaterial uploadCover(Long accountId, MultipartFile file) {
        return materialService.upload(accountId, "image", file);
    }

    private WxMpDraftArticles firstDraftArticle(WxMpDraftInfo info) {
        if (info == null || CollectionUtils.isEmpty(info.getNewsItem())) {
            return null;
        }
        return info.getNewsItem().get(0);
    }

    private WxMpFreePublishArticles firstPublishedArticle(WxMpFreePublishItem item) {
        if (item.getContent() == null || CollectionUtils.isEmpty(item.getContent().getNewsItem())) {
            return null;
        }
        return item.getContent().getNewsItem().get(0);
    }

    private void fillDraftBrief(WeChatDraftVO vo, WxMpDraftArticles article) {
        vo.setTitle(article.getTitle());
        vo.setAuthor(article.getAuthor());
        vo.setDigest(article.getDigest());
        vo.setThumbUrl(article.getThumbUrl());
    }

    private String formatEpoch(Long seconds) {
        if (seconds == null || seconds <= 0) {
            return null;
        }
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(seconds), ZoneId.systemDefault())
                .format(TIME_FORMATTER);
    }

    private String formatUpdateTime(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        try {
            return formatEpoch(Long.valueOf(value));
        } catch (NumberFormatException e) {
            return value;
        }
    }

    private String publishStatusText(int status) {
        return switch (status) {
            case 1 -> "发布中";
            case 2 -> "原创声明失败";
            case 3 -> "常规失败";
            case 4 -> "平台审核失败";
            case 5 -> "用户取消";
            case 6 -> "已删除";
            default -> "未知状态(" + status + ")";
        };
    }
}
