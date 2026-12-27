package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;

public class NeedLoginException extends UnauthorizedException {

    public NeedLoginException() {
        super(ErrorCodes.NEED_LOGIN, ErrorMessages.NEED_LOGIN);
    }
}
