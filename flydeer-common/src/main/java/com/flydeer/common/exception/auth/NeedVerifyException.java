package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;

public class NeedVerifyException extends ForbiddenException {

    public NeedVerifyException() {
        super(ErrorCodes.NEED_VERIFY, ErrorMessages.NEED_VERIFY);
    }
}
