package com.flydeer.common.exception.business;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;

public class PhoneAlreadyBindException extends ConflictException {

    public PhoneAlreadyBindException() {
        super(ErrorCodes.PHONE_ALREADY_BOUND, ErrorMessages.PHONE_ALREADY_BOUND);
    }
}
