package com.flydeer.common.exception.business;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;

public class BindPhoneExceedException extends ConflictException {

    public BindPhoneExceedException() {
        super(ErrorCodes.PHONE_BIND_CONFLICT, ErrorMessages.PHONE_BIND_CONFLICT);
    }
}
