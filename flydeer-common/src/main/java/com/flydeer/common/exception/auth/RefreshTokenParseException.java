package com.flydeer.common.exception.auth;

import com.flydeer.common.exception.ErrorCodes;

public class RefreshTokenParseException extends UnauthorizedException {

    public RefreshTokenParseException() {
        super(ErrorCodes.REFRESH_TOKEN_INVALID, "登陆过期，请返回首页重新登陆");
    }
}
