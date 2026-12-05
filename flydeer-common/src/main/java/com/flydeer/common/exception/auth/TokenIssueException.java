package com.flydeer.common.exception.auth;

import com.flydeer.common.exception.ErrorCodes;

public class TokenIssueException extends AuthorizedException {
    public TokenIssueException() {
        super(ErrorCodes.TOKEN_ISSUE, "Token签发失败");
    }
}
