package com.flydeer.common.exception.business;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.notfound.NotFoundException;

public class UserNotFoundException extends NotFoundException {

    public UserNotFoundException() {
        super(ErrorCodes.USER_NOT_FOUND, "无此用户");
    }
}
