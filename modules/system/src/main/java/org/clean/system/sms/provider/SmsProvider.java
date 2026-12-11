package org.clean.system.sms.provider;

import org.clean.system.sms.entity.SysSmsPlatform;
import org.clean.system.sms.entity.SysSmsTemplate;

import java.util.Map;

/**
 * 短信平台发送策略
 */
public interface SmsProvider {

    String provider();

    /**
     * 发送短信，返回平台请求ID
     */
    String send(SysSmsPlatform platform, SysSmsTemplate template, String phone,
                Map<String, String> params, String secret);
}
