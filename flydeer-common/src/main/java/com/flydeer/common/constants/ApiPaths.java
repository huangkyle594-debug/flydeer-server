package com.flydeer.common.constants;

public final class ApiPaths {

    public static final String API_V1 = "/api/v1";

    public static final String AUTH = API_V1 + "/auth";
    public static final String USERS = API_V1 + "/users";
    public static final String DELEGATIONS = API_V1 + "/delegations";
    public static final String ADMIN = API_V1 + "/admin";
    public static final String COMMON = API_V1 + "/common";
    public static final String STRUCT_MIND = API_V1 + "/struct-mind";
    public static final String ATLASES = STRUCT_MIND + "/atlases";

    public static final String VAR_PROVIDER = "provider";
    public static final String VAR_CODE = "code";
    public static final String VAR_STATE = "state";
    public static final String VAR_ATLAS_ID = "atlasId";
    public static final String VAR_GRAPH_ID = "graphId";
    public static final String VAR_ID = "id";
    public static final String VAR_USER_ID = "userId";

    public static final String AUTH_SMS_CODES = "/sms/codes";
    public static final String AUTH_SMS_SESSIONS = "/sms/sessions";
    public static final String AUTH_OAUTH_PROVIDER = "/oauth/{provider}";
    public static final String AUTH_OAUTH_CALLBACK = "/oauth/{provider}/callback";
    public static final String AUTH_SESSIONS_REFRESH = "/sessions/refresh";
    public static final String AUTH_SESSIONS_CURRENT = "/sessions/current";

    public static final String USERS_ME = "/me";
    public static final String USERS_ME_PHONE = "/me/phone";
    public static final String USERS_ME_PHONE_CODES = "/me/phone/codes";

    public static final String DELEGATIONS_ID = "/{id}";
    public static final String DELEGATIONS_ACCEPTANCE = "/{id}/acceptance";

    public static final String ADMIN_DISABLE_USER = "/users/{userId}/disable";
    public static final String ADMIN_ATLASES = "/atlases";
    public static final String ADMIN_ATLAS_APPROVAL = "/atlases/{atlasId}/approval";

    public static final String COMMON_NOTICE = "/notice";

    public static final String ATLASES_TAGS = "/tags";
    public static final String ATLASES_ID = "/{atlasId}";
    public static final String ATLASES_REVIEW_SUBMISSIONS = "/{atlasId}/review-submissions";

    public static final String GRAPHS_BY_ATLAS = "/atlases/{atlasId}/graphs";
    public static final String GRAPHS_CONTENT_BY_ATLAS = "/atlases/{atlasId}/graphs/content";
    public static final String GRAPHS_ID = "/graphs/{graphId}";
    public static final String GRAPHS_PARENT = "/graphs/{graphId}/parent";

    public static final String OAUTH_CALLBACK_PATH_PREFIX = AUTH + "/oauth/";
    public static final String OAUTH_CALLBACK_SUFFIX = "/callback";

    private ApiPaths() {}
}
