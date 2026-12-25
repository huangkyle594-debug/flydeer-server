package com.flydeer.common.exception.business;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.auth.ForbiddenException;

public class UserInvalidException extends ForbiddenException {

    public UserInvalidException() {
        super(ErrorCodes.USER_DISABLED, "用户已被禁用");
    }
}
