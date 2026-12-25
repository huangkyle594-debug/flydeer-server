package com.flydeer.service.sms.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.sms.aliyun")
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

    private String region = "cn-shanghai";
    /**
     * 固定为 dypnsapi.aliyuncs.com。
     */
    private String endpoint = "dypnsapi.aliyuncs.com";

    private String countryCode = "86";

    /**
     * 验证码位数，4～8，默认 6。
     */
    private long codeLength = 6;
    /**
     * 验证码有效期（秒），默认 300。
     */
    private long validTimeSeconds = 300;
    /**
     * 阿里云侧发送间隔（秒），默认 60。
     */
    private long sendIntervalSeconds = 60;
    /**
     * 模板中有效期变量值（分钟），对应 TemplateParam.min。
     */
    private long templateExpireMinutes = 5;
}
