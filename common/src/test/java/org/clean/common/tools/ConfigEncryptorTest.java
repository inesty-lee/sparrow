package org.clean.common.tools;

import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.jasypt.iv.RandomIvGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * 配置加密工具测试：验证与 application.yml 中 jasypt 配置（算法 + IV 生成器）
 * 一致的加解密往返，确保工具产出的 ENC(...) 能被应用正确解密。
 */
class ConfigEncryptorTest {

    private static final String ALGORITHM = "PBEWITHHMACSHA512ANDAES_256";

    private StandardPBEStringEncryptor encryptor(String key) {
        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        encryptor.setPassword(key);
        encryptor.setAlgorithm(ALGORITHM);
        encryptor.setIvGenerator(new RandomIvGenerator());
        return encryptor;
    }

    @Test
    @DisplayName("加密后可正确解密（与 yml 配置同一算法）")
    void encryptDecryptRoundTrip() {
        StandardPBEStringEncryptor encryptor = encryptor("unit-test-key");
        String plain = "MyDb@Password123";
        String cipher = encryptor.encrypt(plain);
        assertNotEquals(plain, cipher);
        assertEquals(plain, encryptor.decrypt(cipher));
    }

    @Test
    @DisplayName("相同明文两次加密结果不同（随机 IV）")
    void randomIvProducesDifferentCipher() {
        StandardPBEStringEncryptor encryptor = encryptor("unit-test-key");
        assertNotEquals(encryptor.encrypt("same"), encryptor.encrypt("same"));
    }
}
