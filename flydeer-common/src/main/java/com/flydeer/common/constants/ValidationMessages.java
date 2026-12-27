package com.flydeer.common.constants;

public final class ValidationMessages {

    public static final String PHONE_REQUIRED = "手机号不能为空";
    public static final String PHONE_INVALID = "手机号格式有误";
    public static final String SMS_CODE_REQUIRED = "验证码不能为空";
    public static final String USER_ID_REQUIRED = "用户ID不能为空";
    public static final String DELEGATION_ID_REQUIRED = "委托ID不能为空";
    public static final String GRAPH_ID_REQUIRED = "图ID不能为空";
    public static final String ATLAS_ID_REQUIRED = "图集ID不能为空";
    public static final String GRAPH_NAME_REQUIRED = "图名不能为空";
    public static final String GRAPH_NAME_TOO_LONG = "图名最长" + GraphConstants.MAX_NAME_LENGTH;
    public static final String GRAPH_REV_REQUIRED = "rev不能为空";
    public static final String GRAPH_CONTENT_REQUIRED = "content不能为空";
    public static final String GRAPHS_REQUIRED = "graphs不能为空";
    public static final String GRAPH_BATCH_TOO_LARGE = "单次最多保存" + GraphConstants.MAX_BATCH_SIZE + "张图";
    public static final String ATLAS_NAME_REQUIRED = "图集名称不能为空";
    public static final String ATLAS_NAME_TOO_LONG = "图集名称最多" + AtlasConstants.MAX_NAME_LENGTH + "个字符";
    public static final String ATLAS_DESCRIPTION_TOO_LONG = "图集简介最多" + AtlasConstants.MAX_DESCRIPTION_LENGTH + "个字符";
    public static final String ATLAS_TAG_TOO_LONG = "标签最多" + AtlasConstants.MAX_TAG_LENGTH + "个字符";
    public static final String PAGE_TOO_LARGE = "最大查询" + PageConstants.MAX_PAGE + "页";
    public static final String PAGE_SIZE_TOO_LARGE = "分页查询最大值为" + PageConstants.MAX_PAGE_SIZE;
    public static final String QUERY_REQUIRED = "查询条件不能为空";
    public static final String RELATION_REQUIRED = "身份不能为空";
    public static final String AUTH_REQUIRED = "鉴权信息不能为空";
    public static final String CHANNEL_UNKNOWN = "未知登录渠道";
    public static final String OAUTH_CODE_REQUIRED = "登录结果不能为空";
    public static final String OAUTH_STATE_REQUIRED = "签名不能为空";

    private ValidationMessages() {}
}
