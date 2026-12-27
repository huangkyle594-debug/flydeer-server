package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;

public class AccessTokenParseException extends UnauthorizedException {

    public AccessTokenParseException() {
        super(ErrorCodes.ACCESS_TOKEN_INVALID, ErrorMessages.ACCESS_TOKEN_INVALID);
    }
}
