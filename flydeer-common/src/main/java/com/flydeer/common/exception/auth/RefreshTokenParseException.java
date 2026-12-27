package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;

public class RefreshTokenParseException extends UnauthorizedException {

    public RefreshTokenParseException() {
        super(ErrorCodes.REFRESH_TOKEN_INVALID, ErrorMessages.REFRESH_TOKEN_INVALID);
    }
}
