package com.flydeer.common.exception.auth;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.dependency.DependencyException;

public class OauthExchangeException extends DependencyException {

    public OauthExchangeException() {
        super(ErrorCodes.OAUTH_EXCHANGE_FAILED, "第三方验证失败");
    }
}
