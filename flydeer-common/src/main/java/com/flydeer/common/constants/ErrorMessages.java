package com.flydeer.common.constants;

public final class ErrorMessages {

    public static final String NEED_LOGIN = "需要登录态";
    public static final String NEED_VERIFY = "仅对实名用户开放";
    public static final String NEED_ADMIN = "仅对管理员开放";
    public static final String ACCESS_TOKEN_INVALID = "鉴权失败";
    public static final String REFRESH_TOKEN_INVALID = "登录过期，请返回首页重新登录";
    public static final String SMS_SEND_FAILED = "发送短信验证码失败";
    public static final String SMS_VERIFY_FAILED = "短信验证码验证失败";
    public static final String OAUTH_PROVIDER_INVALID = "不支持的登录渠道";
    public static final String OAUTH_VALIDATE_FAILED = "第三方登录失败";
    public static final String OAUTH_EXCHANGE_FAILED = "第三方验证失败";
    public static final String OAUTH_URL_BUILD_FAILED = "构建授权服务器请求失败";
    public static final String TOKEN_ISSUE_FAILED = "Token签发失败";

    public static final String USER_NOT_FOUND = "无此用户";
    public static final String USER_DISABLED = "用户已被禁用";
    public static final String PHONE_ALREADY_BOUND = "已绑定手机号禁止换绑";
    public static final String PHONE_BIND_CONFLICT = "手机号每种类型账号最多绑定一个";
    public static final String PHONE_CHANNEL_OPERATE = "手机号登录无法完成此操作";
    public static final String PHONE_NOT_BOUND = "未绑定手机号实名不能完成此操作";
    public static final String DELEGATE_NOT_FOUND = "授权记录不存在";
    public static final String DELEGATE_SELF = "不能授权给自己";
    public static final String DELEGATE_RELATION_REQUIRED = "身份不能为空";
    public static final String ATLAS_NOT_FOUND = "图集不存在";
    public static final String ATLAS_NOT_VISIBLE = "图集处于不可见状态";
    public static final String ATLAS_NOT_PUBLISHED = "不能查看未发布的图集";
    public static final String ATLAS_FORBIDDEN = "无权操作该图集";
    public static final String ATLAS_PUBLISH_STATE = "仅草稿状态的图集才可提交审核";
    public static final String ATLAS_APPROVE_STATE = "仅待审核状态的图集才可批准发布";
    public static final String GRAPH_NOT_FOUND = "图不存在或无权操作";
    public static final String GRAPH_ID_EXISTS = "图 ID 已存在";
    public static final String GRAPH_ID_EXISTS_INCLUDING_DELETED = "图 ID 已存在（含已删除）";
    public static final String GRAPH_ID_INVALID = "图 ID 格式非法";
    public static final String GRAPH_CONTENT_TOO_LARGE = "图内容超出体积限制";
    public static final String GRAPH_REV_CONFLICT = "图已被修改，请刷新后重试";
    public static final String GRAPH_PARENT_INVALID = "目录位置非法";

    public static final String PROFILE_FIELD_REQUIRED = "至少需要更新一个资料字段";
    public static final String USER_NAME_REQUIRED = "用户名称不能为空";
    public static final String USER_NAME_TOO_LONG_PREFIX = "用户名称最多";
    public static final String AVATAR_URL_TOO_LONG_PREFIX = "头像地址最多";
    public static final String BIO_TOO_LONG_PREFIX = "个人简介最多";
    public static final String CHAR_UNIT = "个字符";
    public static final String AVATAR_URL_SCHEME = "头像地址必须是 http 或 https URL";
    public static final String GRAPH_BATCH_SIZE_PREFIX = "单次最多保存";
    public static final String GRAPH_BATCH_SIZE_SUFFIX = "张图";
    public static final String GRAPH_BATCH_BYTES_EXCEEDED = "批量保存总体积超出限制";
    public static final String GRAPH_LIST_CONTENT_TOO_LARGE = "图集内容总体积超出限制，请改用逐图拉取";
    public static final String GRAPH_CREATE_REV_MUST_BE_ZERO = "创建图时 rev 必须为 0";
    public static final String GRAPH_CONTENT_INVALID_JSON = "content 不是合法 JSON";
    public static final String GRAPH_CONTENT_NOT_OBJECT = "content 必须为 JSON 对象";
    public static final String GRAPH_CONTENT_MISSING_ARRAYS = "content 顶层必须包含 nodes / edges 数组";
    public static final String GRAPH_ATLAS_MISMATCH = "不允许跨图集修改归属";
    public static final String USER_MISSING_AFTER_CONFLICT = "user missing after unique constraint conflict";

    public static final String VALIDATION_FAILED = "参数校验失败";
    public static final String FIELD_INVALID = "参数不合法";
    public static final String MALFORMED_BODY = "请求体无法解析";
    public static final String MISSING_PARAMETER_PREFIX = "缺少必要参数: ";
    public static final String PAYLOAD_TOO_LARGE = "请求体超出体积限制";
    public static final String UNSUPPORTED_MEDIA_TYPE = "不支持的 Content-Type";
    public static final String METHOD_NOT_ALLOWED = "请求方法不被允许";
    public static final String API_NOT_FOUND = "接口不存在";
    public static final String SYSTEM_ERROR = "系统异常";

    public static final String PHONE_HASH_SALT_BLANK = "phone hash salt is blank";
    public static final String SHA256_UNAVAILABLE = "SHA-256 not available";
    public static final String AUTH_CHECK_REQUIRED = "@AuthCheck required";
    public static final String FAILED_TO_READ_BODY = "读取请求体失败";
    public static final String JSON_PARSE_ERROR_PREFIX = "JSON 解析失败: ";
    public static final String MISSING_BODY_PREFIX = "缺少请求体: ";
    public static final String CANNOT_INSTANTIATE_PREFIX = "Cannot instantiate ";
    public static final String OAUTH_STATE_MISSING = "oauth state missing";
    public static final String OAUTH_STATE_INVALID = "invalid oauth state";
    public static final String OAUTH_STATE_SIGNATURE_INVALID = "invalid oauth state signature";
    public static final String OAUTH_STATE_PAYLOAD_INVALID = "invalid oauth state payload";
    public static final String OAUTH_STATE_CHANNEL_MISMATCH = "oauth state channel mismatch";
    public static final String OAUTH_STATE_EXPIRED = "oauth state expired";
    public static final String OAUTH_TOKEN_MISSING = "oauth token missing";
    public static final String OAUTH_USER_ID_MISSING = "oauth user id missing";
    public static final String OAUTH_CALLBACK_BASE_MISSING = "oauth callback base url missing";
    public static final String OAUTH_CHANNEL_UNSUPPORTED_PREFIX = "unsupported oauth channel: ";
    public static final String GRAPH_CONTENT_JSON_INVALID = "invalid graph content json";
    public static final String GRAPH_CONTENT_SERIALIZE_FAILED = "failed to serialize graph content";

    private ErrorMessages() {}
}
