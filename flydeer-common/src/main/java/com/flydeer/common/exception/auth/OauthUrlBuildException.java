package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.system.SystemException;

public class OauthUrlBuildException extends SystemException {

    public OauthUrlBuildException() {
        super(ErrorCodes.OAUTH_URL_BUILD_FAILED, ErrorMessages.OAUTH_URL_BUILD_FAILED);
    }
}
