package org.clean.system.sms.provider;

import org.clean.common.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class SmsProviderFactory {

    private final Map<String, SmsProvider> providers = new HashMap<>();

    public SmsProviderFactory(List<SmsProvider> providerList) {
        for (SmsProvider provider : providerList) {
            providers.put(provider.provider(), provider);
        }
    }

    public SmsProvider get(String provider) {
        SmsProvider result = providers.get(provider);
        if (result == null) {
            throw new BusinessException("不支持的短信平台：" + provider);
        }
        return result;
    }

    public boolean supports(String provider) {
        return providers.containsKey(provider);
    }
}
