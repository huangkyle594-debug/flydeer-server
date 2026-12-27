package com.flydeer.service.sms.provider;

import com.aliyun.sdk.service.dypnsapi20170525.AsyncClient;
import com.aliyun.sdk.service.dypnsapi20170525.models.*;
import com.flydeer.common.constants.SmsConstants;
import com.flydeer.common.exception.auth.SmsSendException;
import com.flydeer.common.exception.auth.SmsVerifyException;
import com.flydeer.service.sms.config.AliyunSmsConfig;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component(SmsConstants.PROVIDER_ALIYUN)
@AllArgsConstructor
public class AliyunSmsProvider implements SmsProvider {

    private final AsyncClient asyncClient;
    private final AliyunSmsConfig aliyunSmsConfig;

    @Override
    public void sendVerifyCode(String phone) throws SmsSendException, ExecutionException, InterruptedException {
        String templateParam =
                String.format(SmsConstants.ALIYUN_TEMPLATE_PARAM, aliyunSmsConfig.getTemplateExpireMinutes());
        SendSmsVerifyCodeRequest request = SendSmsVerifyCodeRequest.builder()
                .phoneNumber(phone)
                .signName(aliyunSmsConfig.getSignName())
                .templateCode(aliyunSmsConfig.getTemplateCode())
                .templateParam(templateParam)
                .countryCode(aliyunSmsConfig.getCountryCode())
                .codeLength(aliyunSmsConfig.getCodeLength())
                .codeType(SmsConstants.ALIYUN_CODE_TYPE)
                .validTime(aliyunSmsConfig.getValidTimeSeconds())
                .interval(aliyunSmsConfig.getSendIntervalSeconds())
                .build();
        SendSmsVerifyCodeResponse response =
                asyncClient.sendSmsVerifyCode(request).get();
        Optional.ofNullable(response)
                .map(SendSmsVerifyCodeResponse::getBody)
                .filter(e -> SmsConstants.ALIYUN_OK.equals(e.getCode()))
                .orElseThrow(SmsSendException::new);
    }

    @Override
    public void checkVerifyCode(String phone, String code)
            throws SmsVerifyException, ExecutionException, InterruptedException {
        CheckSmsVerifyCodeRequest request = CheckSmsVerifyCodeRequest.builder()
                .phoneNumber(phone)
                .verifyCode(code)
                .countryCode(aliyunSmsConfig.getCountryCode())
                .build();
        CheckSmsVerifyCodeResponse response =
                asyncClient.checkSmsVerifyCode(request).get();
        CheckSmsVerifyCodeResponseBody body = response.getBody();

        // 接口 Success/Code=OK 只表示调用成功；是否通过以 VerifyResult=PASS 为准
        Optional.ofNullable(body)
                .filter(e -> SmsConstants.ALIYUN_OK.equals(e.getCode()))
                .map(CheckSmsVerifyCodeResponseBody::getModel)
                .map(CheckSmsVerifyCodeResponseBody.Model::getVerifyResult)
                .filter(SmsConstants.ALIYUN_VERIFY_PASS::equals)
                .orElseThrow(SmsVerifyException::new);
    }
}
