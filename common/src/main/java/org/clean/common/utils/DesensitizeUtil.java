package org.clean.common.utils;

import org.clean.common.enums.DesensitizeType;

/**
 * 脱敏工具：按类型对敏感信息做掩码处理。
 */
public class DesensitizeUtil {

    private DesensitizeUtil() {
    }

    /**
     * 按类型脱敏；null / 空串原样返回
     */
    public static String mask(String value, DesensitizeType type) {
        if (value == null || value.isEmpty() || type == null) {
            return value;
        }
        return switch (type) {
            case PHONE -> maskPhone(value);
            case EMAIL -> maskEmail(value);
            case ID_CARD -> maskIdCard(value);
            case BANK_CARD -> maskBankCard(value);
            case NAME -> maskName(value);
        };
    }

    /** 手机号：保留前 3 后 4 */
    private static String maskPhone(String value) {
        if (value.length() < 7) {
            return maskAll(value);
        }
        return value.substring(0, 3) + "****" + value.substring(value.length() - 4);
    }

    /** 邮箱：保留首字符与完整域名 */
    private static String maskEmail(String value) {
        int at = value.indexOf('@');
        if (at <= 0) {
            return maskAll(value);
        }
        String local = value.substring(0, at);
        String domain = value.substring(at);
        return local.charAt(0) + "***" + domain;
    }

    /** 身份证：保留前 6 后 4 */
    private static String maskIdCard(String value) {
        if (value.length() < 10) {
            return maskAll(value);
        }
        return value.substring(0, 6) + "*".repeat(value.length() - 10) + value.substring(value.length() - 4);
    }

    /** 银行卡：只保留后 4 位 */
    private static String maskBankCard(String value) {
        if (value.length() <= 4) {
            return maskAll(value);
        }
        return "*".repeat(value.length() - 4) + value.substring(value.length() - 4);
    }

    /** 姓名：保留首字 */
    private static String maskName(String value) {
        if (value.length() <= 1) {
            return value;
        }
        return value.charAt(0) + "*".repeat(value.length() - 1);
    }

    private static String maskAll(String value) {
        return "*".repeat(Math.min(value.length(), 8));
    }
}
