package org.clean.system.sms.support;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.jasypt.iv.RandomIvGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 短信平台密钥加解密。
 * 优先使用 app.sms.secret-key，其次复用 JASYPT_ENCRYPTOR_PASSWORD；
 * 两者都未配置时使用开发默认密钥并告警，生产环境必须显式配置。
 */
@Slf4j
@Component
public class SmsSecretCipher {

    private static final String ALGORITHM = "PBEWITHHMACSHA512ANDAES_256";
    private static final String PREFIX = "ENC(";
    private static final String SUFFIX = ")";
    private static final String DEV_KEY = "sparrow-sms-dev-key";

    @Value("${app.sms.secret-key:}")
    private String configuredKey;

    private StandardPBEStringEncryptor encryptor;

    @PostConstruct
    public void init() {
        String key = configuredKey;
        if (!StringUtils.hasText(key)) {
            key = DEV_KEY;
            log.warn("未配置 SMS_SECRET_KEY / JASYPT_ENCRYPTOR_PASSWORD，短信平台密钥将使用开发默认密钥");
        }
        encryptor = new StandardPBEStringEncryptor();
        encryptor.setPassword(key);
        encryptor.setAlgorithm(ALGORITHM);
        encryptor.setIvGenerator(new RandomIvGenerator());
    }

    public String encrypt(String plainText) {
        if (!StringUtils.hasText(plainText)) {
            return null;
        }
        return PREFIX + encryptor.encrypt(plainText) + SUFFIX;
    }

    public String decrypt(String storedText) {
        if (!StringUtils.hasText(storedText)) {
            return null;
        }
        if (storedText.startsWith(PREFIX) && storedText.endsWith(SUFFIX)) {
            return encryptor.decrypt(storedText.substring(PREFIX.length(), storedText.length() - SUFFIX.length()));
        }
        // 兼容手工写入的明文配置
        return storedText;
    }
}
