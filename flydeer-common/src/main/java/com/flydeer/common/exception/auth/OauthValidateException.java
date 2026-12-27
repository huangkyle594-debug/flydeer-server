package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.request.RequestException;

public class OauthValidateException extends RequestException {

    public OauthValidateException() {
        super(ErrorCodes.OAUTH_STATE_INVALID, ErrorMessages.OAUTH_VALIDATE_FAILED);
    }
}
