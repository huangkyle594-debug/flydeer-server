package com.flydeer.service.sms.provider;

import com.flydeer.common.constants.HttpStatusCodes;
import com.flydeer.common.constants.PhoneConstants;
import com.flydeer.common.constants.RedisKeys;
import com.flydeer.common.constants.SmsConstants;
import com.flydeer.common.exception.auth.SmsSendException;
import com.flydeer.common.exception.auth.SmsVerifyException;
import com.flydeer.service.sms.config.HuaweiSmsConfig;
import com.huaweicloud.sdk.smsapi.v1.SMSApiClient;
import com.huaweicloud.sdk.smsapi.v1.model.BatchSendSmsRequest;
import com.huaweicloud.sdk.smsapi.v1.model.BatchSendSmsRequestBody;
import com.huaweicloud.sdk.smsapi.v1.model.BatchSendSmsResponse;
import com.huaweicloud.sdk.smsapi.v1.model.SmsID;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Component(SmsConstants.PROVIDER_HUAWEI)
@AllArgsConstructor
public class HuaweiSmsProvider implements SmsProvider {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final SMSApiClient huaweiSmsClient;
    private final HuaweiSmsConfig huaweiSmsConfig;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public void sendVerifyCode(String phone) throws SmsSendException {
        String code = newCode();
        BatchSendSmsRequestBody body = new BatchSendSmsRequestBody()
                .withFrom(huaweiSmsConfig.getSender())
                .withTo(toE164(phone))
                .withTemplateId(huaweiSmsConfig.getTemplateId())
                .withTemplateParas(templateParas(code));
        if (StringUtils.isNotBlank(huaweiSmsConfig.getSignature())) {
            body.withSignature(huaweiSmsConfig.getSignature());
        }
        BatchSendSmsResponse response = huaweiSmsClient.batchSendSms(new BatchSendSmsRequest().withBody(body));
        Optional.ofNullable(response)
                .filter(e -> e.getHttpStatusCode() == HttpStatusCodes.OK)
                .filter(e -> SmsConstants.HUAWEI_OK.equals(response.getCode()))
                .map(BatchSendSmsResponse::getResult)
                .map(this::firstStatus)
                .filter(SmsConstants.HUAWEI_OK::equals)
                .orElseThrow(SmsSendException::new);
        stringRedisTemplate
                .opsForValue()
                .set(codeKey(phone), code, Duration.ofSeconds(huaweiSmsConfig.getValidTimeSeconds()));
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
        int length = huaweiSmsConfig.getCodeLength();
        String format = SmsConstants.CODE_FORMAT_PREFIX + length + SmsConstants.CODE_FORMAT_SUFFIX;
        int bound = (int) Math.pow(SmsConstants.DECIMAL_BASE, length);
        return String.format(format, RANDOM.nextInt(bound));
    }

    private String templateParas(String code) {
        return SmsConstants.HUAWEI_TEMPLATE_PARAS_PREFIX
                + code
                + SmsConstants.HUAWEI_TEMPLATE_PARAS_MID
                + huaweiSmsConfig.getTemplateExpireMinutes()
                + SmsConstants.HUAWEI_TEMPLATE_PARAS_SUFFIX;
    }

    private String toE164(String phone) {
        if (phone.startsWith(PhoneConstants.E164_PLUS)) {
            return phone;
        }
        return PhoneConstants.E164_PLUS + huaweiSmsConfig.getCountryCode() + phone;
    }

    private String firstStatus(List<SmsID> result) {
        return Optional.ofNullable(result)
                .filter(e -> !CollectionUtils.isEmpty(e))
                .map(List::getFirst)
                .map(SmsID::getStatus)
                .orElse(null);
    }

    private static String codeKey(String phone) {
        return RedisKeys.SMS_HUAWEI_CODE_PREFIX + phone;
    }
}
