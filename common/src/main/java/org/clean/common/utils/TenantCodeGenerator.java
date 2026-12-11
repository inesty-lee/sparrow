package org.clean.common.utils;

import java.security.SecureRandom;

/**
 * 租户编码生成器
 * 生成安全、防爆破的租户编码
 * 
 * 特点：
 * 1. 使用SecureRandom生成密码学安全的随机数
 * 2. 8位字母数字混合编码，排除易混淆字符（0,O,1,I,l）
 * 3. 理论组合数约 28^8 = 377亿种可能，防爆破
 */
public class TenantCodeGenerator {

    /**
     * 可用字符集，排除易混淆字符 0,O,1,I,l
     */
    private static final String AVAILABLE_CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    
    /**
     * 默认编码长度
     */
    private static final int DEFAULT_LENGTH = 8;
    
    /**
     * 安全随机数生成器
     */
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * 生成租户编码
     * @return 8位随机编码
     */
    public static String generate() {
        return generate(DEFAULT_LENGTH);
    }

    /**
     * 生成指定长度的租户编码
     * @param length 编码长度
     * @return 随机编码
     */
    public static String generate(int length) {
        if (length < 6) {
            throw new IllegalArgumentException("租户编码长度不能小于6位");
        }
        
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = SECURE_RANDOM.nextInt(AVAILABLE_CHARS.length());
            sb.append(AVAILABLE_CHARS.charAt(index));
        }
        return sb.toString();
    }

    /**
     * 生成带前缀的租户编码
     * @param prefix 前缀
     * @return 带前缀的编码，如 T_XXXXXXXX
     */
    public static String generateWithPrefix(String prefix) {
        return prefix + "_" + generate();
    }

    /**
     * 校验租户编码格式是否合法
     * @param code 租户编码
     * @return 是否合法
     */
    public static boolean isValidFormat(String code) {
        if (code == null || code.length() < 6) {
            return false;
        }
        // 只允许字母和数字
        return code.matches("^[A-Za-z0-9_]+$");
    }
}
