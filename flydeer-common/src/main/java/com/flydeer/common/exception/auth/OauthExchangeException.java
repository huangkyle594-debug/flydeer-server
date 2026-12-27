package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.dependency.DependencyException;

public class OauthExchangeException extends DependencyException {

    public OauthExchangeException() {
        super(ErrorCodes.OAUTH_EXCHANGE_FAILED, ErrorMessages.OAUTH_EXCHANGE_FAILED);
    }
}
