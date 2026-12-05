package com.flydeer.service.sms.config;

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
@ConfigurationProperties(prefix = "app.sms.tencent")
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
    private String region = "ap-guangzhou";

    /**
     * 默认就近接入 sms.tencentcloudapi.com。
     */
    private String endpoint = "sms.tencentcloudapi.com";

    private String countryCode = "86";

    /**
     * 验证码位数，1～6。腾讯云验证码模板变量最长 6 位纯数字。
     */
    private int codeLength = 6;

    /**
     * 验证码有效期（秒），同时作为 Redis TTL。
     */
    private long validTimeSeconds = 300;

    /**
     * 模板第二个变量，有效期分钟数，须为纯数字。
     */
    private long templateExpireMinutes = 5;
}
