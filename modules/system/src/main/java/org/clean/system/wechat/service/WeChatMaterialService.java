package org.clean.system.wechat.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialFileBatchGetResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialNews;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialNewsBatchGetResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialUploadResult;
import me.chanjar.weixin.mp.bean.material.WxMpNewsArticle;
import org.clean.common.exception.BusinessException;
import org.clean.system.wechat.entity.SysWechatAccount;
import org.clean.system.wechat.entity.SysWechatMaterial;
import org.clean.system.wechat.mapper.SysWechatMaterialMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WeChatMaterialService {

    private final SysWechatMaterialMapper materialMapper;
    private final WeChatAccountService accountService;
    private final WeChatApiClient apiClient;

    public Page<SysWechatMaterial> page(Integer pageNumber, Integer pageSize, Long accountId, String materialType) {
        QueryWrapper query = QueryWrapper.create()
                .eq(SysWechatMaterial::getAccountId, accountId)
                .eq(SysWechatMaterial::getMaterialType, materialType, StringUtils.hasText(materialType))
                .orderBy(SysWechatMaterial::getWxUpdateTime, false);
        return materialMapper.paginate(new Page<>(pageNumber, pageSize), query);
    }

    @Transactional(rollbackFor = Exception.class)
    public int sync(Long accountId, String type) {
        if (!StringUtils.hasText(type)) {
            throw new BusinessException("素材类型不能为空");
        }
        SysWechatAccount account = accountService.getById(accountId);
        int offset = 0;
        int total = Integer.MAX_VALUE;
        int count = 0;
        while (offset < total) {
            if ("news".equals(type)) {
                WxMpMaterialNewsBatchGetResult result = apiClient.batchGetNewsMaterial(account, offset, 20);
                total = result.getTotalCount();
                List<WxMpMaterialNewsBatchGetResult.WxMaterialNewsBatchGetNewsItem> items = result.getItems();
                if (items == null || items.isEmpty()) {
                    break;
                }
                for (WxMpMaterialNewsBatchGetResult.WxMaterialNewsBatchGetNewsItem item : items) {
                    upsertNews(accountId, item);
                    count++;
                }
                offset += items.size();
            } else {
                WxMpMaterialFileBatchGetResult result = apiClient.batchGetFileMaterial(account, type, offset, 20);
                total = result.getTotalCount();
                List<WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem> items = result.getItems();
                if (items == null || items.isEmpty()) {
                    break;
                }
                for (WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem item : items) {
                    upsertFile(accountId, type, item);
                    count++;
                }
                offset += items.size();
            }
        }
        return count;
    }

    private void upsertFile(Long accountId, String type,
                            WxMpMaterialFileBatchGetResult.WxMaterialFileBatchGetNewsItem item) {
        String mediaId = item.getMediaId();
        if (!StringUtils.hasText(mediaId)) {
            return;
        }
        SysWechatMaterial material = findOrCreate(accountId, mediaId);
        material.setMaterialType(type);
        material.setName(item.getName());
        material.setUrl(item.getUrl());
        if (item.getUpdateTime() != null) {
            material.setWxUpdateTime(toLocalDateTime(item.getUpdateTime()));
        }
        save(material);
    }

    private void upsertNews(Long accountId,
                            WxMpMaterialNewsBatchGetResult.WxMaterialNewsBatchGetNewsItem item) {
        String mediaId = item.getMediaId();
        if (!StringUtils.hasText(mediaId)) {
            return;
        }
        SysWechatMaterial material = findOrCreate(accountId, mediaId);
        material.setMaterialType("news");
        WxMpMaterialNews content = item.getContent();
        if (content != null && !content.isEmpty()) {
            WxMpNewsArticle first = content.getArticles().get(0);
            material.setName(first.getTitle());
            material.setUrl(first.getUrl());
            material.setThumbMediaId(first.getThumbMediaId());
        }
        if (item.getUpdateTime() != null) {
            material.setWxUpdateTime(toLocalDateTime(item.getUpdateTime()));
        }
        save(material);
    }

    private SysWechatMaterial findOrCreate(Long accountId, String mediaId) {
        SysWechatMaterial material = materialMapper.selectOneByQuery(QueryWrapper.create()
                .eq(SysWechatMaterial::getAccountId, accountId)
                .eq(SysWechatMaterial::getMediaId, mediaId));
        if (material == null) {
            material = new SysWechatMaterial();
            material.setAccountId(accountId);
            material.setMediaId(mediaId);
        }
        return material;
    }

    private void save(SysWechatMaterial material) {
        if (material.getId() == null) {
            materialMapper.insert(material);
        } else {
            materialMapper.update(material);
        }
    }

    private LocalDateTime toLocalDateTime(java.util.Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    public SysWechatMaterial upload(Long accountId, String type, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的素材");
        }
        if (!StringUtils.hasText(type)) {
            throw new BusinessException("素材类型不能为空");
        }
        SysWechatAccount account = accountService.getById(accountId);
        try {
            WxMpMaterialUploadResult result = apiClient.addMaterial(
                    account, type, file.getBytes(), file.getOriginalFilename());
            String mediaId = result.getMediaId();
            if (!StringUtils.hasText(mediaId)) {
                throw new BusinessException("上传素材失败: 未返回media_id");
            }
            SysWechatMaterial material = new SysWechatMaterial();
            material.setAccountId(accountId);
            material.setMediaId(mediaId);
            material.setMaterialType(type);
            material.setName(file.getOriginalFilename());
            material.setUrl(result.getUrl());
            material.setSize(file.getSize());
            material.setWxUpdateTime(LocalDateTime.now());
            materialMapper.insert(material);
            return material;
        } catch (IOException e) {
            throw new BusinessException("读取上传文件失败");
        }
    }

    public void delete(Long id) {
        SysWechatMaterial material = materialMapper.selectOneById(id);
        if (material == null) {
            throw new BusinessException("素材不存在");
        }
        SysWechatAccount account = accountService.getById(material.getAccountId());
        apiClient.delMaterial(account, material.getMediaId());
        materialMapper.physicalDeleteById(id);
    }
}
