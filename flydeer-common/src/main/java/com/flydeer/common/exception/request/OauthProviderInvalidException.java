package com.flydeer.common.exception.request;

import com.flydeer.common.exception.ErrorCodes;

public class OauthProviderInvalidException extends BadRequestException {

    public OauthProviderInvalidException() {
        super(ErrorCodes.OAUTH_PROVIDER_INVALID, "不支持的登录渠道");
    }
}
