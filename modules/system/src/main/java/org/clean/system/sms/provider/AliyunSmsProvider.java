package org.clean.system.sms.provider;

import com.alibaba.fastjson2.JSON;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;
import com.aliyuncs.profile.DefaultProfile;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.sms.entity.SysSmsPlatform;
import org.clean.system.sms.entity.SysSmsTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Map;

@Slf4j
@Component
public class AliyunSmsProvider implements SmsProvider {

    private static final String DEFAULT_REGION = "cn-hangzhou";

    @Override
    public String provider() {
        return "aliyun";
    }

    @Override
    public String send(SysSmsPlatform platform, SysSmsTemplate template, String phone,
                       Map<String, String> params, String secret) {
        String region = StringUtils.hasText(platform.getRegion()) ? platform.getRegion() : DEFAULT_REGION;
        String signName = StringUtils.hasText(template.getSignName()) ? template.getSignName() : platform.getSignName();
        try {
            DefaultProfile profile = DefaultProfile.getProfile(region, platform.getAccessKeyId(), secret);
            IAcsClient client = new DefaultAcsClient(profile);

            SendSmsRequest request = new SendSmsRequest();
            request.setPhoneNumbers(phone);
            request.setSignName(signName);
            request.setTemplateCode(template.getTemplateCode());
            request.setTemplateParam(JSON.toJSONString(params));

            SendSmsResponse response = client.getAcsResponse(request);
            if (!"OK".equalsIgnoreCase(response.getCode())) {
                throw new SmsSendException(response.getCode(), response.getMessage());
            }
            log.info("阿里云短信发送成功：phone={}, template={}, requestId={}",
                    maskPhone(phone), template.getTemplateCode(), response.getRequestId());
            return response.getRequestId();
        } catch (SmsSendException e) {
            throw e;
        } catch (Exception e) {
            throw new SmsSendException("ALIYUN_ERROR", e.getMessage());
        }
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
