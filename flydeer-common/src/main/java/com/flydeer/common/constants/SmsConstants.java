package com.flydeer.common.constants;

public final class SmsConstants {

    public static final String PROVIDER_MOCK = "mock";
    public static final String PROVIDER_ALIYUN = "aliyun";
    public static final String PROVIDER_TENCENT = "tencent";
    public static final String PROVIDER_HUAWEI = "huawei";

    public static final String ALIYUN_OK = "OK";
    public static final String ALIYUN_VERIFY_PASS = "PASS";
    public static final String TENCENT_OK = "Ok";
    public static final String HUAWEI_OK = "000000";
    public static final String ALIYUN_TEMPLATE_PARAM = "{\"code\":\"##code##\",\"min\":\"%d\"}";
    public static final String HUAWEI_TEMPLATE_PARAS_PREFIX = "[\"";
    public static final String HUAWEI_TEMPLATE_PARAS_MID = "\",\"";
    public static final String HUAWEI_TEMPLATE_PARAS_SUFFIX = "\"]";

    public static final String ALIYUN_DEFAULT_REGION = "cn-shanghai";
    public static final String ALIYUN_DEFAULT_ENDPOINT = "dypnsapi.aliyuncs.com";
    public static final String TENCENT_DEFAULT_REGION = "ap-guangzhou";
    public static final String TENCENT_DEFAULT_ENDPOINT = "sms.tencentcloudapi.com";
    public static final String HUAWEI_DEFAULT_REGION = "cn-north-4";
    public static final String HUAWEI_DEFAULT_ENDPOINT = "https://smsapi.cn-north-4.myhuaweicloud.com";

    public static final String CODE_FORMAT_PREFIX = "%0";
    public static final String CODE_FORMAT_SUFFIX = "d";
    public static final int DECIMAL_BASE = 10;
    public static final int DEFAULT_CODE_LENGTH = 6;
    public static final long DEFAULT_VALID_TIME_SECONDS = 300;
    public static final long DEFAULT_SEND_INTERVAL_SECONDS = 60;
    public static final long DEFAULT_TEMPLATE_EXPIRE_MINUTES = 5;
    public static final long ALIYUN_CODE_TYPE = 1L;

    private SmsConstants() {}
}
