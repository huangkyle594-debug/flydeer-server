package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.dependency.DependencyException;

public class SmsSendException extends DependencyException {

    public SmsSendException() {
        super(ErrorCodes.SMS_SEND_FAILED, ErrorMessages.SMS_SEND_FAILED);
    }
}
