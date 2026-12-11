package org.clean.system.sms.provider;

import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.sms.v20210111.SmsClient;
import com.tencentcloudapi.sms.v20210111.models.SendSmsRequest;
import com.tencentcloudapi.sms.v20210111.models.SendSmsResponse;
import com.tencentcloudapi.sms.v20210111.models.SendStatus;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.sms.entity.SysSmsPlatform;
import org.clean.system.sms.entity.SysSmsTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class TencentSmsProvider implements SmsProvider {

    private static final String DEFAULT_REGION = "ap-guangzhou";
    private static final String ENDPOINT = "sms.tencentcloudapi.com";

    @Override
    public String provider() {
        return "tencent";
    }

    @Override
    public String send(SysSmsPlatform platform, SysSmsTemplate template, String phone,
                       Map<String, String> params, String secret) {
        if (!StringUtils.hasText(platform.getAppId())) {
            throw new SmsSendException("TENCENT_APP_ID_EMPTY", "腾讯云短信需要配置 SmsSdkAppId");
        }
        String region = StringUtils.hasText(platform.getRegion()) ? platform.getRegion() : DEFAULT_REGION;
        String signName = StringUtils.hasText(template.getSignName()) ? template.getSignName() : platform.getSignName();
        try {
            Credential credential = new Credential(platform.getAccessKeyId(), secret);
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint(ENDPOINT);
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);
            SmsClient client = new SmsClient(credential, region, clientProfile);

            SendSmsRequest request = new SendSmsRequest();
            request.setSmsSdkAppId(platform.getAppId());
            request.setSignName(signName);
            request.setTemplateId(template.getTemplateCode());
            request.setPhoneNumberSet(new String[]{normalizePhone(phone)});
            request.setTemplateParamSet(buildParams(template, params));

            SendSmsResponse response = client.SendSms(request);
            SendStatus[] statuses = response.getSendStatusSet();
            if (statuses == null || statuses.length == 0) {
                throw new SmsSendException("TENCENT_EMPTY_RESPONSE", "腾讯云短信未返回发送状态");
            }
            SendStatus status = statuses[0];
            if (!"Ok".equalsIgnoreCase(status.getCode())) {
                throw new SmsSendException(status.getCode(), status.getMessage());
            }
            log.info("腾讯云短信发送成功：phone={}, template={}, serialNo={}",
                    maskPhone(phone), template.getTemplateCode(), status.getSerialNo());
            return StringUtils.hasText(status.getSerialNo()) ? status.getSerialNo() : response.getRequestId();
        } catch (SmsSendException e) {
            throw e;
        } catch (TencentCloudSDKException e) {
            throw new SmsSendException(e.getErrorCode(), e.getMessage());
        } catch (Exception e) {
            throw new SmsSendException("TENCENT_ERROR", e.getMessage());
        }
    }

    private String[] buildParams(SysSmsTemplate template, Map<String, String> params) {
        List<String> values = new ArrayList<>();
        String names = template.getParamNames();
        if (StringUtils.hasText(names)) {
            for (String name : names.split(",")) {
                String key = name.trim();
                if (StringUtils.hasText(key)) {
                    values.add(params.getOrDefault(key, ""));
                }
            }
        } else {
            values.addAll(params.values());
        }
        return values.toArray(new String[0]);
    }

    private String normalizePhone(String phone) {
        return phone.startsWith("+") ? phone : "+86" + phone;
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
