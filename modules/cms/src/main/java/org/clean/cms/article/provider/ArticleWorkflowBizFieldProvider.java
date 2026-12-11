package org.clean.cms.article.provider;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.workflow.spi.WorkflowBizField;
import org.clean.common.workflow.spi.WorkflowBizFieldGroup;
import org.clean.common.workflow.spi.WorkflowBizFieldProvider;
import org.clean.cms.article.entity.Article;
import org.clean.cms.article.mapper.ArticleMapper;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 文章发布审批（bizType=article_publish）的字段目录提供者。
 *
 * <p>字段目录与 {@link Article} 实体一一对应，"流程模板 - 配置字段"页面按此目录
 * 勾选展示项；发起审批时引擎用 {@link #loadBizSnapshot(String)} 从文章详情权威
 * 补全 formData，保证勾选的字段一定能存进审批单并正确展示。
 *
 * <p>直接注入 ArticleMapper（而非 ArticleService）：ArticleService 反向依赖流程
 * 引擎（发起审批），若经 Service 构造注入会形成 Spring 循环依赖。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ArticleWorkflowBizFieldProvider implements WorkflowBizFieldProvider {

    private final ArticleMapper articleMapper;
    private final ObjectMapper objectMapper;

    @Override
    public String bizType() {
        return "article_publish";
    }

    @Override
    public String moduleName() {
        return "文章发布";
    }

    @Override
    public List<WorkflowBizFieldGroup> catalog() {
        WorkflowBizFieldGroup basic = WorkflowBizFieldGroup.of("基本信息");
        basic.getFields().add(WorkflowBizField.of("title", "文章标题", "text"));
        basic.getFields().add(WorkflowBizField.of("author", "作者", "text"));
        basic.getFields().add(WorkflowBizField.of("summary", "文章摘要", "text"));
        basic.getFields().add(WorkflowBizField.of("publishTime", "发布时间", "datetime"));

        WorkflowBizFieldGroup content = WorkflowBizFieldGroup.of("正文");
        content.getFields().add(WorkflowBizField.of("content", "正文内容", "html"));

        WorkflowBizFieldGroup cover = WorkflowBizFieldGroup.of("封面");
        cover.getFields().add(WorkflowBizField.of("coverImage", "封面图", "image"));

        return List.of(basic, content, cover);
    }

    @Override
    public Map<String, Object> loadBizSnapshot(String bizId) {
        Article article = articleMapper.selectOneById(Long.valueOf(bizId));
        if (article == null) {
            return null;
        }
        Map<String, Object> snapshot = objectMapper.convertValue(article, new TypeReference<Map<String, Object>>() {});
        // 保证 Map 迭代顺序与实体字段声明一致（LinkedHashMap），仅保留目录相关的可读字段
        Map<String, Object> ordered = new LinkedHashMap<>();
        for (String key : List.of("id", "title", "author", "summary", "publishTime", "content", "coverImage")) {
            if (snapshot.containsKey(key)) {
                ordered.put(key, snapshot.get(key));
            }
        }
        return ordered;
    }
}
