package org.clean.cms.comment.enums;

public enum CommentStatusEnum {
    PENDING(0, "待审核"),
    APPROVED(1, "已通过"),
    REJECTED(2, "已拒绝");

    private final Integer value;
    private final String desc;

    CommentStatusEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public Integer getValue() { return value; }
    public String getDesc() { return desc; }
}
