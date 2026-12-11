package org.clean.system.sms.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.system.auth.sms.LogSmsSender;
import org.clean.system.sms.dto.SmsTestDTO;
import org.clean.system.sms.entity.SysSmsLog;
import org.clean.system.sms.entity.SysSmsPlatform;
import org.clean.system.sms.entity.SysSmsTemplate;
import org.clean.system.sms.provider.SmsProvider;
import org.clean.system.sms.provider.SmsProviderFactory;
import org.clean.system.sms.provider.SmsSendException;
import org.clean.system.sms.support.SmsSecretCipher;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 场景化短信发送入口：负责模板选择、平台故障切换、发送日志和本地日志兜底。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmsSendService {

    public static final String SCENE_TEST = "TEST";

    private final SysSmsTemplateService templateService;
    private final SysSmsPlatformService platformService;
    private final SysSmsLogService logService;
    private final SmsProviderFactory providerFactory;
    private final SmsSecretCipher secretCipher;
    private final LogSmsSender logSmsSender;

    /**
     * 按业务场景发送短信，优先默认平台，失败时尝试其他已启用平台。
     */
    public String send(String scene, String phone, Map<String, String> params) {
        validatePhone(phone);
        List<SysSmsPlatform> platformList = platformService.listEnabled();
        Map<Long, SysSmsPlatform> platformMap = platformList.stream()
                .collect(Collectors.toMap(SysSmsPlatform::getId, Function.identity()));

        List<SysSmsTemplate> candidates = templateService.listEnabledByScene(scene).stream()
                .filter(template -> platformMap.containsKey(template.getPlatformId()))
                .sorted(Comparator
                        .comparing((SysSmsTemplate template) ->
                                Integer.valueOf(1).equals(platformMap.get(template.getPlatformId()).getIsDefault()) ? 0 : 1)
                        .thenComparing(SysSmsTemplate::getId, Comparator.reverseOrder()))
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            return fallbackLog(scene, phone, params);
        }

        String lastError = null;
        for (SysSmsTemplate template : candidates) {
            SysSmsPlatform platform = platformMap.get(template.getPlatformId());
            try {
                return sendWithTemplate(scene, phone, params, platform, template);
            } catch (Exception e) {
                lastError = e.getMessage();
                log.warn("短信发送失败，尝试下一个平台：platform={}, scene={}, error={}",
                        platform.getName(), scene, e.getMessage());
            }
        }
        throw new BusinessException("短信发送失败：" + (lastError == null ? "未知错误" : lastError));
    }

    /**
     * 指定平台和模板发送测试短信
     */
    public String testSend(SmsTestDTO dto) {
        validatePhone(dto.getPhone());
        SysSmsPlatform platform = platformService.getEnabledById(dto.getPlatformId());
        SysSmsTemplate template = templateService.getEntityById(dto.getTemplateId());
        if (!Integer.valueOf(1).equals(template.getState())) {
            throw new BusinessException("短信模板已禁用");
        }
        if (!platform.getId().equals(template.getPlatformId())) {
            throw new BusinessException("模板不属于所选短信平台");
        }
        Map<String, String> params = dto.getParams() == null ? Map.of() : dto.getParams();
        return sendWithTemplate(SCENE_TEST, dto.getPhone(), params, platform, template);
    }

    private String sendWithTemplate(String scene, String phone, Map<String, String> params,
                                    SysSmsPlatform platform, SysSmsTemplate template) {
        long start = System.currentTimeMillis();
        SysSmsLog smsLog = new SysSmsLog();
        smsLog.setScene(scene);
        smsLog.setPhone(maskPhone(phone));
        smsLog.setPlatformId(platform.getId());
        smsLog.setPlatformName(platform.getName());
        smsLog.setProvider(platform.getProvider());
        smsLog.setTemplateId(template.getId());
        smsLog.setTemplateCode(template.getTemplateCode());
        smsLog.setOperatorId(currentOperatorId());

        try {
            String secret = secretCipher.decrypt(platform.getAccessKeySecret());
            if (!StringUtils.hasText(secret)) {
                throw new SmsSendException("SECRET_EMPTY", "短信平台密钥未配置");
            }
            SmsProvider provider = providerFactory.get(platform.getProvider());
            String requestId = provider.send(platform, template, phone, params, secret);
            smsLog.setStatus(1);
            smsLog.setRequestId(requestId);
            smsLog.setCostTime(System.currentTimeMillis() - start);
            logService.save(smsLog);
            return requestId;
        } catch (SmsSendException e) {
            fillFailure(smsLog, start, e.getErrorCode(), e.getMessage());
            throw e;
        } catch (Exception e) {
            fillFailure(smsLog, start, "SMS_ERROR", e.getMessage());
            throw new SmsSendException("SMS_ERROR", e.getMessage());
        }
    }

    private void fillFailure(SysSmsLog smsLog, long start, String errorCode, String errorMessage) {
        smsLog.setStatus(0);
        smsLog.setErrorCode(errorCode);
        smsLog.setErrorMessage(errorMessage);
        smsLog.setCostTime(System.currentTimeMillis() - start);
        logService.save(smsLog);
    }

    private String fallbackLog(String scene, String phone, Map<String, String> params) {
        String code = params == null ? null : params.get("code");
        if (StringUtils.hasText(code)) {
            log.warn("未配置短信平台/模板，使用日志兜底：scene={}, phone={}", scene, maskPhone(phone));
            logSmsSender.send(phone, code);
            return "log";
        }
        throw new BusinessException("未配置短信平台或场景模板：" + scene);
    }

    private void validatePhone(String phone) {
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("请输入正确的手机号");
        }
    }

    private Long currentOperatorId() {
        SessionUser user = AuthContextHolder.getUser();
        return user == null ? null : user.getUserId();
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
