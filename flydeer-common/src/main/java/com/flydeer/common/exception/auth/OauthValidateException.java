package com.flydeer.common.exception.auth;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.request.RequestException;

public class OauthValidateException extends RequestException {

    public OauthValidateException() {
        super(ErrorCodes.OAUTH_STATE_INVALID, "第三方登录失败");
    }
}
