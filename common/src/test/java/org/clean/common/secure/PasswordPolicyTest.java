package org.clean.common.secure;

import org.clean.common.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordPolicyTest {

    @Test
    void 合法密码通过校验() {
        assertDoesNotThrow(() -> PasswordPolicy.validate("abcd1234"));
        assertDoesNotThrow(() -> PasswordPolicy.validate("Demo@123456"));
    }

    @Test
    void 空密码被拒绝() {
        assertThrows(BusinessException.class, () -> PasswordPolicy.validate(null));
        assertThrows(BusinessException.class, () -> PasswordPolicy.validate(""));
    }

    @Test
    void 长度不足被拒绝() {
        assertThrows(BusinessException.class, () -> PasswordPolicy.validate("abc123"));
    }

    @Test
    void 缺少字母或数字被拒绝() {
        assertThrows(BusinessException.class, () -> PasswordPolicy.validate("12345678"));
        assertThrows(BusinessException.class, () -> PasswordPolicy.validate("abcdefgh"));
    }

    @Test
    void 包含空格被拒绝() {
        assertThrows(BusinessException.class, () -> PasswordPolicy.validate("abcd 1234"));
    }
}
