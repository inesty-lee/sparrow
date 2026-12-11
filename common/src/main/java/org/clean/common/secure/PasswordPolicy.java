package org.clean.common.secure;

import org.clean.common.exception.BusinessException;

/**
 * 密码强度策略：8-32 位，必须同时包含字母和数字，不允许空白字符。
 */
public final class PasswordPolicy {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 32;

    private PasswordPolicy() {
    }

    /**
     * 校验密码强度，不满足时抛出 {@link BusinessException}。
     */
    public static void validate(String password) {
        if (password == null || password.isEmpty()) {
            throw new BusinessException("密码不能为空");
        }
        if (password.length() < MIN_LENGTH || password.length() > MAX_LENGTH) {
            throw new BusinessException("密码长度必须在 " + MIN_LENGTH + "-" + MAX_LENGTH + " 个字符之间");
        }
        if (password.chars().anyMatch(Character::isWhitespace)) {
            throw new BusinessException("密码不能包含空格");
        }
        boolean hasLetter = password.chars().anyMatch(Character::isLetter);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw new BusinessException("密码必须同时包含字母和数字");
        }
    }
}
