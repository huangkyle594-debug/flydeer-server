package com.flydeer.service.sms;

import com.flydeer.common.exception.auth.SmsSendException;
import com.flydeer.common.exception.auth.SmsVerifyException;
import com.flydeer.service.sms.config.SmsConfig;
import com.flydeer.service.sms.provider.SmsProvider;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@AllArgsConstructor
public class SmsVerifyService {

    private final SmsConfig smsConfig;
    private final Map<String, SmsProvider> providerMap;

    public void sendVerifyCode(String phone) throws SmsSendException {
        try {
            providerMap.get(smsConfig.getProvider()).sendVerifyCode(phone);
        } catch (Exception e) {
            throw new SmsSendException();
        }
    }

    public void checkVerifyCode(String phone, String code) throws SmsVerifyException {
        try {
            providerMap.get(smsConfig.getProvider()).checkVerifyCode(phone, code);
        } catch (Exception e) {
            throw new SmsVerifyException();
        }
    }
}
