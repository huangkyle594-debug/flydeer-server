package com.flydeer.service.sms.provider;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("mock")
public class MockedSmsProvider implements SmsProvider {

    @Override
    public void sendVerifyCode(String phone) {
        log.info("Mock SMS verify code sent to {}", phone);
    }

    @Override
    public void checkVerifyCode(String phone, String code) {
        log.info("Mock SMS verify code accepted for {}", phone);
    }
}
