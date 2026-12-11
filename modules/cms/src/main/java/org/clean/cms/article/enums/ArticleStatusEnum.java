package org.clean.cms.article.enums;

import com.mybatisflex.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文章状态枚举
 */
@Getter
@AllArgsConstructor
public enum ArticleStatusEnum {

    DRAFT(0, "草稿"),
    PENDING_APPROVAL(3, "待审批"),
    PUBLISHED(1, "已发布"),
    OFFLINE(2, "已下架"),
    APPROVAL_REJECTED(4, "审批拒绝");

    @EnumValue
    private final Integer value;
    private final String desc;

    public static ArticleStatusEnum fromValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (ArticleStatusEnum status : values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        return null;
    }
}