package com.flydeer.service.sms.config;

import com.flydeer.common.constants.ConfigPrefixes;
import com.flydeer.common.constants.PhoneConstants;
import com.flydeer.common.constants.SmsConstants;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 华为云消息&短信（MSGSMS {@code POST /sms/batchSendSms/v1}）。
 *
 * <p>短信服务没有核验接口。验证码由业务侧生成，发送成功后写入 Redis，校验通过后删除。
 * {@code templateParas} 按模板变量顺序下发，须与变量长度一致，
 * 例如模板「您的验证码：${1}，请于${2}分钟内填写」对应 {@code ["验证码","分钟"]}。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = ConfigPrefixes.SMS_HUAWEI)
public class HuaweiSmsConfig {

    /**
     * 短信应用 APP_Key。
     */
    private String appKey;

    /**
     * 短信应用 APP_Secret。
     */
    private String appSecret;

    /**
     * 签名通道号，控制台「签名管理」中查看，例如 csms100000001。
     */
    private String sender;

    /**
     * 签名名称。仅通用模板必填，验证码模板由通道号绑定签名，留空即可。
     */
    private String signature;

    /**
     * 已审核通过的模板 ID。
     */
    private String templateId;

    /**
     * 接入地域。国内可选 cn-north-4、cn-south-1。
     */
    private String region = SmsConstants.HUAWEI_DEFAULT_REGION;

    /**
     * APP 接入地址。
     */
    private String endpoint = SmsConstants.HUAWEI_DEFAULT_ENDPOINT;

    private String countryCode = PhoneConstants.COUNTRY_CODE_CN;

    /**
     * 验证码位数。须不超过模板变量允许的长度，验证码模板常见为 6。
     */
    private int codeLength = SmsConstants.DEFAULT_CODE_LENGTH;

    /**
     * 验证码有效期（秒），同时作为 Redis TTL。
     */
    private long validTimeSeconds = SmsConstants.DEFAULT_VALID_TIME_SECONDS;

    /**
     * 模板第二个变量，有效期分钟数。
     */
    private long templateExpireMinutes = SmsConstants.DEFAULT_TEMPLATE_EXPIRE_MINUTES;
}
