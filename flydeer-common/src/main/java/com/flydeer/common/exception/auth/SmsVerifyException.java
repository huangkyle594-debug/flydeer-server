package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.request.RequestException;

public class SmsVerifyException extends RequestException {

    public SmsVerifyException() {
        super(ErrorCodes.SMS_CODE_INVALID, ErrorMessages.SMS_VERIFY_FAILED);
    }
}
