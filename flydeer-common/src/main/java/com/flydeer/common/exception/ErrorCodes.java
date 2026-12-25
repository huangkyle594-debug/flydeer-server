package com.flydeer.common.exception;

/**
 * Shared API error codes.
 *
 * <p>Encoding: {@code A BB CC}
 * <ul>
 *   <li>{@code A} — error type (1 request, 2 auth, 3 not found, 4 conflict,
 *       5 business rule, 6 rate limit, 7 dependency, 9 system)</li>
 *   <li>{@code BB} — module (00 common, 01 auth, 02 user, 03 delegate,
 *       04 atlas, 05 graph, 09 admin)</li>
 *   <li>{@code CC} — sequence, {@code 00} reserved for the segment header</li>
 * </ul>
 *
 * <p>See {@code doc/generate/14-错误码.md} before adding a new code.
 */
public final class ErrorCodes {

    public static final int SUCCESS = 0;

    // --- 1xxxx request ---
    public static final int BAD_REQUEST = 10000;
    public static final int VALIDATION_FAILED = 10001;
    public static final int MALFORMED_BODY = 10002;
    public static final int MISSING_PARAMETER = 10003;
    public static final int PAYLOAD_TOO_LARGE = 10004;
    public static final int UNSUPPORTED_MEDIA_TYPE = 10005;
    public static final int METHOD_NOT_ALLOWED = 10006;

    public static final int DELEGATE_RELATION_REQUIRED = 10301;

    public static final int GRAPH_CONTENT_TOO_LARGE = 10501;
    public static final int GRAPH_PARENT_INVALID = 10502;
    public static final int GRAPH_ID_INVALID = 10503;

    // --- 2xxxx auth ---
    public static final int UNAUTHORIZED = 20000;
    public static final int NEED_LOGIN = 20001;
    public static final int ACCESS_TOKEN_INVALID = 20002;
    public static final int REFRESH_TOKEN_INVALID = 20003;

    public static final int SMS_CODE_INVALID = 20101;
    public static final int OAUTH_STATE_INVALID = 20102;

    public static final int FORBIDDEN = 21000;
    public static final int NEED_VERIFY = 21001;
    public static final int NEED_ADMIN = 21002;
    public static final int USER_DISABLED = 21003;
    public static final int ATLAS_FORBIDDEN = 21401;

    // --- 3xxxx not found ---
    public static final int NOT_FOUND = 30000;
    public static final int USER_NOT_FOUND = 30201;
    public static final int DELEGATE_NOT_FOUND = 30301;
    public static final int ATLAS_NOT_FOUND = 30401;
    public static final int ATLAS_NOT_VISIBLE = 30402;
    public static final int ATLAS_NOT_PUBLISHED = 30403;
    public static final int GRAPH_NOT_FOUND = 30501;

    // --- 4xxxx conflict ---
    public static final int CONFLICT = 40000;
    public static final int PHONE_ALREADY_BOUND = 40201;
    public static final int PHONE_BIND_CONFLICT = 40202;
    public static final int ATLAS_PUBLISH_STATE = 40401;
    public static final int ATLAS_APPROVE_STATE = 40402;
    public static final int GRAPH_REV_CONFLICT = 40501;
    public static final int GRAPH_ID_EXISTS = 40502;

    // --- 5xxxx business rule ---
    public static final int BUSINESS_RULE = 50000;
    public static final int PHONE_CHANNEL_OPERATE = 50201;
    public static final int PHONE_NOT_BOUND = 50202;
    public static final int DELEGATE_SELF = 50301;

    // --- 6xxxx rate limit ---
    public static final int RATE_LIMITED = 60000;
    public static final int SMS_RATE_LIMITED = 60101;
    public static final int LOGIN_RATE_LIMITED = 60102;

    // --- 7xxxx dependency ---
    public static final int DEPENDENCY_FAILED = 70000;
    public static final int SMS_SEND_FAILED = 70101;
    public static final int OAUTH_EXCHANGE_FAILED = 70103;
    public static final int DEPENDENCY_TIMEOUT = 70104;

    // --- 9xxxx system ---
    public static final int INTERNAL_ERROR = 90000;
    public static final int TOKEN_ISSUE_FAILED = 90001;
    public static final int DATA_ACCESS_ERROR = 90002;
    public static final int OAUTH_URL_BUILD_FAILED = 90003;
    public static final int UNKNOWN = 99999;

    private ErrorCodes() {}
}
