package com.flydeer.service.sms.config;

import com.flydeer.common.constants.ConfigPrefixes;
import com.flydeer.common.constants.PhoneConstants;
import com.flydeer.common.constants.SmsConstants;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = ConfigPrefixes.SMS_ALIYUN)
public class AliyunSmsConfig {

    private String accessKeyId;

    private String accessKeySecret;
    /**
     * 号码认证控制台赠送签名名称。
     */
    private String signName;
    /**
     * 号码认证控制台赠送模板 CODE，例如 100001。
     */
    private String templateCode;

    private String region = SmsConstants.ALIYUN_DEFAULT_REGION;
    /**
     * 固定为 dypnsapi.aliyuncs.com。
     */
    private String endpoint = SmsConstants.ALIYUN_DEFAULT_ENDPOINT;

    private String countryCode = PhoneConstants.COUNTRY_CODE_CN;

    /**
     * 验证码位数，4～8，默认 6。
     */
    private long codeLength = SmsConstants.DEFAULT_CODE_LENGTH;
    /**
     * 验证码有效期（秒），默认 300。
     */
    private long validTimeSeconds = SmsConstants.DEFAULT_VALID_TIME_SECONDS;
    /**
     * 阿里云侧发送间隔（秒），默认 60。
     */
    private long sendIntervalSeconds = SmsConstants.DEFAULT_SEND_INTERVAL_SECONDS;
    /**
     * 模板中有效期变量值（分钟），对应 TemplateParam.min。
     */
    private long templateExpireMinutes = SmsConstants.DEFAULT_TEMPLATE_EXPIRE_MINUTES;
}
