package com.flydeer.common.exception.request;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;

public class OauthProviderInvalidException extends BadRequestException {

    public OauthProviderInvalidException() {
        super(ErrorCodes.OAUTH_PROVIDER_INVALID, ErrorMessages.OAUTH_PROVIDER_INVALID);
    }
}
