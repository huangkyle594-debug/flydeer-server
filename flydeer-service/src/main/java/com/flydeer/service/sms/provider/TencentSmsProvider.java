package com.flydeer.service.sms.provider;

import com.flydeer.common.constants.PhoneConstants;
import com.flydeer.common.constants.RedisKeys;
import com.flydeer.common.constants.SmsConstants;
import com.flydeer.common.exception.auth.SmsSendException;
import com.flydeer.common.exception.auth.SmsVerifyException;
import com.flydeer.service.sms.config.TencentSmsConfig;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.sms.v20210111.SmsClient;
import com.tencentcloudapi.sms.v20210111.models.SendSmsRequest;
import com.tencentcloudapi.sms.v20210111.models.SendSmsResponse;
import com.tencentcloudapi.sms.v20210111.models.SendStatus;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Strings;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component(SmsConstants.PROVIDER_TENCENT)
@AllArgsConstructor
public class TencentSmsProvider implements SmsProvider {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final SmsClient tencentSmsClient;
    private final TencentSmsConfig tencentSmsConfig;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public void sendVerifyCode(String phone) throws SmsSendException {
        String code = newCode();
        SendSmsRequest request = new SendSmsRequest();
        request.setSmsSdkAppId(tencentSmsConfig.getSdkAppId());
        request.setSignName(tencentSmsConfig.getSignName());
        request.setTemplateId(tencentSmsConfig.getTemplateId());
        request.setTemplateParamSet(new String[] {code, String.valueOf(tencentSmsConfig.getTemplateExpireMinutes())});
        request.setPhoneNumberSet(new String[] {toE164(phone)});

        try {
            SendSmsResponse response = tencentSmsClient.SendSms(request);
            Optional.ofNullable(response)
                    .map(this::firstStatus)
                    .filter(e -> SmsConstants.TENCENT_OK.equals(e.getCode()))
                    .orElseThrow(SmsSendException::new);
        } catch (TencentCloudSDKException e) {
            log.warn("Tencent SendSms failed: {}", e.getErrorCode());
            throw new SmsSendException();
        }
        stringRedisTemplate
                .opsForValue()
                .set(codeKey(phone), code, Duration.ofSeconds(tencentSmsConfig.getValidTimeSeconds()));
    }

    @Override
    public void checkVerifyCode(String phone, String code) throws SmsVerifyException {
        String cached = stringRedisTemplate.opsForValue().get(codeKey(phone));
        if (!Strings.CS.equals(cached, code)) {
            throw new SmsVerifyException();
        }
        stringRedisTemplate.delete(codeKey(phone));
    }

    private String newCode() {
        int length = tencentSmsConfig.getCodeLength();
        String format = SmsConstants.CODE_FORMAT_PREFIX + length + SmsConstants.CODE_FORMAT_SUFFIX;
        int bound = (int) Math.pow(SmsConstants.DECIMAL_BASE, length);
        return String.format(format, RANDOM.nextInt(bound));
    }

    private String toE164(String phone) {
        if (phone.startsWith(PhoneConstants.E164_PLUS)) {
            return phone;
        }
        return PhoneConstants.E164_PLUS + tencentSmsConfig.getCountryCode() + phone;
    }

    private SendStatus firstStatus(SendSmsResponse response) {
        return Optional.ofNullable(response)
                .map(SendSmsResponse::getSendStatusSet)
                .filter(e -> e.length != 0)
                .map(e -> e[0])
                .orElse(null);
    }

    private static String codeKey(String phone) {
        return RedisKeys.SMS_TENCENT_CODE_PREFIX + phone;
    }
}
