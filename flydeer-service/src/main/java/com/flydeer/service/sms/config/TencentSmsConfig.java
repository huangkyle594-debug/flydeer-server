package com.flydeer.service.sms.config;

import com.flydeer.common.constants.ConfigPrefixes;
import com.flydeer.common.constants.PhoneConstants;
import com.flydeer.common.constants.SmsConstants;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 腾讯云短信（SMS {@code SendSms}，版本 2021-01-11）。
 *
 * <p>短信服务没有核验接口。验证码由业务侧生成，发送成功后写入 Redis，校验通过后删除。
 * 验证码类模板的变量只能是 0～6 位纯数字，正文变量顺序须与下发参数一致，
 * 例如：您的验证码：{1}，请于{2}分钟内填写。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = ConfigPrefixes.SMS_TENCENT)
public class TencentSmsConfig {

    private String secretId;

    private String secretKey;

    /**
     * 短信控制台应用 SdkAppId，例如 1400006666。
     */
    private String sdkAppId;

    /**
     * 已审核通过的签名内容，国内短信必填。
     */
    private String signName;

    /**
     * 已审核通过的正文模板 ID。
     */
    private String templateId;

    /**
     * 接入地域，例如 ap-guangzhou。
     */
    private String region = SmsConstants.TENCENT_DEFAULT_REGION;

    /**
     * 默认就近接入 sms.tencentcloudapi.com。
     */
    private String endpoint = SmsConstants.TENCENT_DEFAULT_ENDPOINT;

    private String countryCode = PhoneConstants.COUNTRY_CODE_CN;

    /**
     * 验证码位数，1～6。腾讯云验证码模板变量最长 6 位纯数字。
     */
    private int codeLength = SmsConstants.DEFAULT_CODE_LENGTH;

    /**
     * 验证码有效期（秒），同时作为 Redis TTL。
     */
    private long validTimeSeconds = SmsConstants.DEFAULT_VALID_TIME_SECONDS;

    /**
     * 模板第二个变量，有效期分钟数，须为纯数字。
     */
    private long templateExpireMinutes = SmsConstants.DEFAULT_TEMPLATE_EXPIRE_MINUTES;
}
