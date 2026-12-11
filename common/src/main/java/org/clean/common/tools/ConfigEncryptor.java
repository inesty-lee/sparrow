package org.clean.common.tools;

import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.jasypt.iv.RandomIvGenerator;

/**
 * 配置加密工具：生成可写入 yml 的 ENC(密文)。
 *
 * <p>用法（密钥与 application.yml 中的 JASYPT_ENCRYPTOR_PASSWORD 保持一致）：
 * <pre>
 *   java -cp "web/target/web.jar" org.clean.common.tools.ConfigEncryptor 我的密钥 明文密码
 *   # 输出示例：ENC(AbCdEf...)  —— 把它填到 yml 的对应配置项即可
 * </pre>
 *
 * <p>算法与 application.yml 中 jasypt.encryptor 的配置保持一致
 * （PBEWITHHMACSHA512ANDAES_256 + RandomIvGenerator）。
 */
public class ConfigEncryptor {

    private static final String ALGORITHM = "PBEWITHHMACSHA512ANDAES_256";

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("用法: ConfigEncryptor <密钥> <明文1> [明文2 ...]");
            System.out.println("说明: 密钥需与运行环境变量 JASYPT_ENCRYPTOR_PASSWORD 一致");
            return;
        }
        String key = args[0];
        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        encryptor.setPassword(key);
        encryptor.setAlgorithm(ALGORITHM);
        encryptor.setIvGenerator(new RandomIvGenerator());

        for (int i = 1; i < args.length; i++) {
            String plain = args[i];
            String cipher = encryptor.encrypt(plain);
            System.out.printf("明文: %s%n密文: ENC(%s)%n%n", plain, cipher);
            // 自校验：立即解密验证，防止算法配置不一致导致生产启动失败
            if (!plain.equals(encryptor.decrypt(cipher))) {
                System.err.println("警告: 自校验失败，请检查算法配置");
            }
        }
    }
}
