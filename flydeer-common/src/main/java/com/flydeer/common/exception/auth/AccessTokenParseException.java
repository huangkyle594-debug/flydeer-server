package com.flydeer.common.exception.auth;

import com.flydeer.common.exception.ErrorCodes;

public class AccessTokenParseException extends UnauthorizedException {

    public AccessTokenParseException() {
        super(ErrorCodes.ACCESS_TOKEN_INVALID, "鉴权失败");
    }
}
