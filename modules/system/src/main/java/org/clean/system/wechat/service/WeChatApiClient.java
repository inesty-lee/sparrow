package org.clean.system.wechat.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.kefu.WxMpKefuMessage;
import me.chanjar.weixin.mp.bean.material.WxMpMaterial;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialFileBatchGetResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialNewsBatchGetResult;
import me.chanjar.weixin.mp.bean.draft.WxMpAddDraft;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftInfo;
import me.chanjar.weixin.mp.bean.draft.WxMpDraftList;
import me.chanjar.weixin.mp.bean.draft.WxMpUpdateDraft;
import me.chanjar.weixin.mp.bean.comment.WxMpCommentListVo;
import me.chanjar.weixin.mp.bean.freepublish.WxMpFreePublishInfo;
import me.chanjar.weixin.mp.bean.freepublish.WxMpFreePublishList;
import me.chanjar.weixin.mp.bean.freepublish.WxMpFreePublishStatus;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import me.chanjar.weixin.mp.bean.material.WxMediaImgUploadResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialUploadResult;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import me.chanjar.weixin.mp.bean.result.WxMpUserList;
import me.chanjar.weixin.mp.bean.tag.WxUserTag;
import me.chanjar.weixin.mp.bean.template.WxMpTemplate;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.clean.common.exception.BusinessException;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

/**
 * 微信公众号 API 客户端，基于 WxJava 实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WeChatApiClient {

    private final WeChatClientFactory clientFactory;

    public JSONObject getMenu(SysWechatAccount account) {
        return toJson(getRemoteMenu(account));
    }

    public WxMpMenu getRemoteMenu(SysWechatAccount account) {
        try {
            return mp(account).getMenuService().menuGet();
        } catch (WxErrorException e) {
            throw error("查询公众号菜单", e);
        }
    }

    public JSONObject createMenu(SysWechatAccount account, Object menu) {
        try {
            mp(account).getMenuService().menuCreate(JSON.toJSONString(menu));
            return ok();
        } catch (WxErrorException e) {
            throw error("发布公众号菜单", e);
        }
    }

    public JSONObject deleteMenu(SysWechatAccount account) {
        try {
            mp(account).getMenuService().menuDelete();
            return ok();
        } catch (WxErrorException e) {
            throw error("删除公众号菜单", e);
        }
    }

    public WxMpUserList getUserPage(SysWechatAccount account, String nextOpenId) {
        try {
            return mp(account).getUserService().userList(nextOpenId);
        } catch (WxErrorException e) {
            throw error("获取公众号粉丝列表", e);
        }
    }

    public List<WxMpUser> batchGetUserInfo(SysWechatAccount account, List<String> openIds) {
        try {
            return mp(account).getUserService().userInfoList(openIds);
        } catch (WxErrorException e) {
            throw error("获取公众号粉丝详情", e);
        }
    }

    public void updateRemark(SysWechatAccount account, String openId, String remark) {
        try {
            mp(account).getUserService().userUpdateRemark(openId, remark == null ? "" : remark);
        } catch (WxErrorException e) {
            throw error("更新粉丝备注", e);
        }
    }

    public List<WxUserTag> getTags(SysWechatAccount account) {
        try {
            return mp(account).getUserTagService().tagGet();
        } catch (WxErrorException e) {
            throw error("获取公众号标签", e);
        }
    }

    public WxUserTag createTag(SysWechatAccount account, String name) {
        try {
            return mp(account).getUserTagService().tagCreate(name);
        } catch (WxErrorException e) {
            throw error("创建公众号标签", e);
        }
    }

    public void updateTag(SysWechatAccount account, Long tagId, String name) {
        try {
            mp(account).getUserTagService().tagUpdate(tagId, name);
        } catch (WxErrorException e) {
            throw error("更新公众号标签", e);
        }
    }

    public void deleteTag(SysWechatAccount account, Long tagId) {
        try {
            mp(account).getUserTagService().tagDelete(tagId);
        } catch (WxErrorException e) {
            throw error("删除公众号标签", e);
        }
    }

    public void batchTagging(SysWechatAccount account, List<String> openIds, Long tagId, boolean tagging) {
        String[] openIdArray = openIds.toArray(new String[0]);
        try {
            if (tagging) {
                mp(account).getUserTagService().batchTagging(tagId, openIdArray);
            } else {
                mp(account).getUserTagService().batchUntagging(tagId, openIdArray);
            }
        } catch (WxErrorException e) {
            throw error(tagging ? "批量打标签" : "批量取消标签", e);
        }
    }

    public WxMpMaterialFileBatchGetResult batchGetFileMaterial(SysWechatAccount account, String type,
                                                               int offset, int count) {
        try {
            return mp(account).getMaterialService().materialFileBatchGet(type, offset, count);
        } catch (WxErrorException e) {
            throw error("获取公众号素材", e);
        }
    }

    public WxMpMaterialNewsBatchGetResult batchGetNewsMaterial(SysWechatAccount account, int offset, int count) {
        try {
            return mp(account).getMaterialService().materialNewsBatchGet(offset, count);
        } catch (WxErrorException e) {
            throw error("获取公众号图文素材", e);
        }
    }

    public WxMpMaterialUploadResult addMaterial(SysWechatAccount account, String type, byte[] data, String fileName) {
        String suffix = "";
        if (fileName != null) {
            int dot = fileName.lastIndexOf('.');
            if (dot > 0) {
                suffix = fileName.substring(dot);
            }
        }
        File temp = null;
        try {
            temp = File.createTempFile("wechat-material-", suffix);
            Files.write(temp.toPath(), data);
            WxMpMaterial material = new WxMpMaterial();
            material.setName(fileName);
            material.setFile(temp);
            if ("video".equalsIgnoreCase(type)) {
                material.setVideoTitle(fileName == null ? "video" : fileName);
                material.setVideoIntroduction("");
            }
            return mp(account).getMaterialService().materialFileUpload(type, material);
        } catch (WxErrorException e) {
            throw error("上传公众号素材", e);
        } catch (Exception e) {
            log.error("上传公众号素材失败, appId={}, type={}", account.getAppId(), type, e);
            throw new BusinessException("上传素材失败");
        } finally {
            if (temp != null && temp.exists() && !temp.delete()) {
                log.warn("临时素材文件删除失败: {}", temp.getAbsolutePath());
            }
        }
    }

    public void delMaterial(SysWechatAccount account, String mediaId) {
        try {
            mp(account).getMaterialService().materialDelete(mediaId);
        } catch (WxErrorException e) {
            throw error("删除公众号素材", e);
        }
    }

    public String sendTemplateMessage(SysWechatAccount account, WxMpTemplateMessage message) {
        try {
            return mp(account).getTemplateMsgService().sendTemplateMsg(message);
        } catch (WxErrorException e) {
            throw error("发送模板消息", e);
        }
    }

    public List<WxMpTemplate> listTemplates(SysWechatAccount account) {
        try {
            return mp(account).getTemplateMsgService().getAllPrivateTemplate();
        } catch (WxErrorException e) {
            throw error("获取模板列表", e);
        }
    }

    public String addTemplate(SysWechatAccount account, String templateIdShort) {
        try {
            return mp(account).getTemplateMsgService().addTemplate(templateIdShort);
        } catch (WxErrorException e) {
            throw error("添加模板", e);
        }
    }

    public void deleteTemplate(SysWechatAccount account, String templateId) {
        try {
            mp(account).getTemplateMsgService().delPrivateTemplate(templateId);
        } catch (WxErrorException e) {
            throw error("删除模板", e);
        }
    }

    public String uploadArticleImage(SysWechatAccount account, byte[] data, String fileName) {
        String suffix = "";
        if (fileName != null) {
            int dot = fileName.lastIndexOf('.');
            if (dot > 0) {
                suffix = fileName.substring(dot);
            }
        }
        File temp = null;
        try {
            temp = File.createTempFile("wechat-article-image-", suffix);
            Files.write(temp.toPath(), data);
            WxMediaImgUploadResult result = mp(account).getMaterialService().mediaImgUpload(temp);
            return result.getUrl();
        } catch (WxErrorException e) {
            throw error("上传图文正文图片", e);
        } catch (Exception e) {
            log.error("上传图文正文图片失败, appId={}", account.getAppId(), e);
            throw new BusinessException("上传图文正文图片失败");
        } finally {
            if (temp != null && temp.exists() && !temp.delete()) {
                log.warn("临时图片文件删除失败: {}", temp.getAbsolutePath());
            }
        }
    }

    public WxMpDraftList listDrafts(SysWechatAccount account, int offset, int count) {
        try {
            return mp(account).getDraftService().listDraft(offset, count, 0);
        } catch (WxErrorException e) {
            throw error("获取草稿列表", e);
        }
    }

    public WxMpDraftInfo getDraft(SysWechatAccount account, String mediaId) {
        try {
            return mp(account).getDraftService().getDraft(mediaId);
        } catch (WxErrorException e) {
            throw error("获取草稿详情", e);
        }
    }

    public String addDraft(SysWechatAccount account, WxMpAddDraft draft) {
        try {
            return mp(account).getDraftService().addDraft(draft);
        } catch (WxErrorException e) {
            throw error("新建草稿", e);
        }
    }

    public Boolean updateDraft(SysWechatAccount account, WxMpUpdateDraft draft) {
        try {
            return mp(account).getDraftService().updateDraft(draft);
        } catch (WxErrorException e) {
            throw error("更新草稿", e);
        }
    }

    public Boolean deleteDraft(SysWechatAccount account, String mediaId) {
        try {
            return mp(account).getDraftService().delDraft(mediaId);
        } catch (WxErrorException e) {
            throw error("删除草稿", e);
        }
    }

    /**
     * 提交发布，同时保留微信返回的 msg_data_id，用于留言管理。
     */
    public JSONObject submitPublish(SysWechatAccount account, String mediaId) {
        try {
            JSONObject body = new JSONObject();
            body.put("media_id", mediaId);
            String json = mp(account).post(WxMpApiUrl.FreePublish.SUBMIT, body.toJSONString());
            return JSON.parseObject(json);
        } catch (WxErrorException e) {
            throw error("发布图文", e);
        }
    }

    public WxMpFreePublishInfo getPublishedArticle(SysWechatAccount account, String articleId) {
        try {
            return mp(account).getFreePublishService().getArticleFromId(articleId);
        } catch (WxErrorException e) {
            throw error("获取已发布文章", e);
        }
    }

    public WxMpCommentListVo listComments(SysWechatAccount account, String msgDataId, int index,
                                         int begin, int count, int type) {
        try {
            return mp(account).getCommentService().list(msgDataId, index, begin, count, type);
        } catch (WxErrorException e) {
            throw error("获取评论列表", e);
        }
    }

    public void deleteComment(SysWechatAccount account, String msgDataId, int index, Long userCommentId) {
        try {
            mp(account).getCommentService().delete(msgDataId, index, userCommentId);
        } catch (WxErrorException e) {
            throw error("删除评论", e);
        }
    }

    public void replyComment(SysWechatAccount account, String msgDataId, int index, Long userCommentId, String content) {
        try {
            mp(account).getCommentService().replyAdd(msgDataId, index, userCommentId, content);
        } catch (WxErrorException e) {
            throw error("回复评论", e);
        }
    }

    public void deleteCommentReply(SysWechatAccount account, String msgDataId, int index, Long userCommentId) {
        try {
            mp(account).getCommentService().replyDelete(msgDataId, index, userCommentId);
        } catch (WxErrorException e) {
            throw error("删除评论回复", e);
        }
    }

    public void markCommentElect(SysWechatAccount account, String msgDataId, int index, Long userCommentId) {
        try {
            mp(account).getCommentService().markElect(msgDataId, index, userCommentId);
        } catch (WxErrorException e) {
            throw error("精选评论", e);
        }
    }

    public void unmarkCommentElect(SysWechatAccount account, String msgDataId, int index, Long userCommentId) {
        try {
            mp(account).getCommentService().unmarkElect(msgDataId, index, userCommentId);
        } catch (WxErrorException e) {
            throw error("取消精选评论", e);
        }
    }

    public void openComments(SysWechatAccount account, String msgDataId, int index) {
        try {
            mp(account).getCommentService().open(msgDataId, index);
        } catch (WxErrorException e) {
            throw error("打开评论", e);
        }
    }

    public void closeComments(SysWechatAccount account, String msgDataId, int index) {
        try {
            mp(account).getCommentService().close(msgDataId, index);
        } catch (WxErrorException e) {
            throw error("关闭评论", e);
        }
    }

    public WxMpFreePublishStatus getPublishStatus(SysWechatAccount account, String publishId) {
        try {
            return mp(account).getFreePublishService().getPushStatus(publishId);
        } catch (WxErrorException e) {
            throw error("查询发布状态", e);
        }
    }

    public WxMpFreePublishList listPublished(SysWechatAccount account, int offset, int count) {
        try {
            return mp(account).getFreePublishService().getPublicationRecords(offset, count, 0);
        } catch (WxErrorException e) {
            throw error("获取已发布图文", e);
        }
    }

    public Boolean deletePublished(SysWechatAccount account, String articleId) {
        try {
            return mp(account).getFreePublishService().deletePushAllArticle(articleId);
        } catch (WxErrorException e) {
            throw error("删除已发布图文", e);
        }
    }

    public JSONObject sendCustomerMessage(SysWechatAccount account, WxMpKefuMessage message) {
        try {
            String response = mp(account).getKefuService().sendKefuMessageWithResponse(message);
            return JSON.parseObject(response);
        } catch (WxErrorException e) {
            throw error("发送客服消息", e);
        }
    }

    public WxJsapiSignature createJsapiSignature(SysWechatAccount account, String url) {
        try {
            return mp(account).createJsapiSignature(url);
        } catch (WxErrorException e) {
            throw error("获取JS-SDK签名", e);
        }
    }

    public String buildOAuthUrl(SysWechatAccount account, String redirectUri, String scope) {
        return mp(account).getOAuth2Service().buildAuthorizationUrl(redirectUri, scope, "STATE");
    }

    public WxOAuth2AccessToken oauthAccessToken(SysWechatAccount account, String code) {
        try {
            return mp(account).getOAuth2Service().getAccessToken(code);
        } catch (WxErrorException e) {
            throw error("获取网页授权access_token", e);
        }
    }

    public WxOAuth2UserInfo oauthUserInfo(SysWechatAccount account, WxOAuth2AccessToken accessToken) {
        try {
            return mp(account).getOAuth2Service().getUserInfo(accessToken, "zh_CN");
        } catch (WxErrorException e) {
            throw error("获取网页授权用户信息", e);
        }
    }

    private WxMpService mp(SysWechatAccount account) {
        return clientFactory.getMpService(account);
    }

    private JSONObject toJson(Object value) {
        return JSON.parseObject(JSON.toJSONString(value));
    }

    private JSONObject ok() {
        JSONObject result = new JSONObject();
        result.put("errcode", 0);
        result.put("errmsg", "ok");
        return result;
    }

    private BusinessException error(String action, WxErrorException e) {
        log.error("{}失败, errCode={}", action, e.getError() == null ? null : e.getError().getErrorCode(), e);
        String message = e.getError() == null ? e.getMessage() : e.getError().getErrorMsg();
        return new BusinessException(action + "失败: " + message);
    }
}
