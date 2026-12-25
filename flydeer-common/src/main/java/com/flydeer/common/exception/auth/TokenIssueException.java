package com.flydeer.common.exception.auth;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.system.SystemException;

public class TokenIssueException extends SystemException {

    public TokenIssueException() {
        super(ErrorCodes.TOKEN_ISSUE_FAILED, "Token签发失败");
    }
}
