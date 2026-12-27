package com.flydeer.common.exception.business;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.auth.ForbiddenException;

public class UserInvalidException extends ForbiddenException {

    public UserInvalidException() {
        super(ErrorCodes.USER_DISABLED, ErrorMessages.USER_DISABLED);
    }
}
