package com.flydeer.common.constants;

public final class OauthConstants {

    public static final String PARAM_CLIENT_ID = "client_id";
    public static final String PARAM_CLIENT_SECRET = "client_secret";
    public static final String PARAM_REDIRECT_URI = "redirect_uri";
    public static final String PARAM_RESPONSE_TYPE = "response_type";
    public static final String PARAM_CODE = "code";
    public static final String PARAM_STATE = "state";
    public static final String PARAM_SCOPE = "scope";
    public static final String PARAM_GRANT_TYPE = "grant_type";
    public static final String PARAM_ACCESS_TOKEN = "access_token";
    public static final String GRANT_AUTHORIZATION_CODE = "authorization_code";
    public static final String RESPONSE_TYPE_CODE = "code";
    public static final String JSON_ACCESS_TOKEN = "access_token";
    public static final String JSON_ID = "id";
    public static final String JSON_LOGIN = "login";
    public static final String JSON_NAME = "name";
    public static final String JSON_AVATAR_URL = "avatar_url";
    public static final String JSON_AVATAR = "avatar";
    public static final String JSON_BIO = "bio";
    public static final String PROVIDER_GITEE = "gitee";
    public static final String PROVIDER_GITHUB = "github";
    public static final String STATE_SIGNATURE_SEPARATOR = ".";
    public static final String STATE_SIGNATURE_SPLIT_REGEX = "\\.";
    public static final String STATE_PAYLOAD_SEPARATOR = ":";
    public static final int STATE_PART_COUNT = 2;

    private OauthConstants() {}
}
