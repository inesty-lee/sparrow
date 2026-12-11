package org.clean.common.utils;

import org.clean.common.enums.DesensitizeType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 脱敏工具单元测试
 */
class DesensitizeUtilTest {

    @Test
    @DisplayName("手机号：保留前3后4")
    void maskPhone() {
        assertEquals("138****8888", DesensitizeUtil.mask("13812348888", DesensitizeType.PHONE));
        // 长度不足 7 位时整体掩码（掩码位数与原文长度一致）
        assertEquals("*****", DesensitizeUtil.mask("12345", DesensitizeType.PHONE));
    }

    @Test
    @DisplayName("邮箱：保留首字符与域名")
    void maskEmail() {
        assertEquals("a***@example.com", DesensitizeUtil.mask("admin@example.com", DesensitizeType.EMAIL));
        assertEquals("x***@test.cn", DesensitizeUtil.mask("xyz@test.cn", DesensitizeType.EMAIL));
    }

    @Test
    @DisplayName("身份证：保留前6后4")
    void maskIdCard() {
        assertEquals("510104********1234", DesensitizeUtil.mask("510104199001011234", DesensitizeType.ID_CARD));
    }

    @Test
    @DisplayName("银行卡：只保留后4位")
    void maskBankCard() {
        assertEquals("************1234", DesensitizeUtil.mask("6222021234561234", DesensitizeType.BANK_CARD));
    }

    @Test
    @DisplayName("姓名：保留首字")
    void maskName() {
        assertEquals("张*", DesensitizeUtil.mask("张三", DesensitizeType.NAME));
        assertEquals("欧**", DesensitizeUtil.mask("欧阳修", DesensitizeType.NAME));
        assertEquals("李", DesensitizeUtil.mask("李", DesensitizeType.NAME));
    }

    @Test
    @DisplayName("null 与空串原样返回")
    void nullAndEmptyPassThrough() {
        assertNull(DesensitizeUtil.mask(null, DesensitizeType.PHONE));
        assertEquals("", DesensitizeUtil.mask("", DesensitizeType.PHONE));
    }
}
