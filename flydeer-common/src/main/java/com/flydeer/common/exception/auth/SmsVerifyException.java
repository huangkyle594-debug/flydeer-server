package com.flydeer.common.exception.auth;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.request.RequestException;

public class SmsVerifyException extends RequestException {

    public SmsVerifyException() {
        super(ErrorCodes.SMS_CODE_INVALID, "短信验证码验证失败");
    }
}
