package com.flydeer.service.sms.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 短信通道选择。{@code provider} 为 {@code SmsProvider} 的 Bean 名：{@code aliyun}、{@code tencent}、{@code huawei}、{@code mock}。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.sms")
public class SmsConfig {

    private String provider;
}
