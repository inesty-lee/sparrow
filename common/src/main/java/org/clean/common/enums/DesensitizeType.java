package org.clean.common.enums;

/**
 * 脱敏数据类型
 */
public enum DesensitizeType {

    /** 手机号：138****8888 */
    PHONE,

    /** 邮箱：a***@example.com */
    EMAIL,

    /** 身份证：510***********1234 */
    ID_CARD,

    /** 银行卡：只保留后四位 */
    BANK_CARD,

    /** 姓名：张*（保留首字） */
    NAME
}
