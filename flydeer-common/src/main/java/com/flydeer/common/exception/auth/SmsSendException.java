package com.flydeer.common.exception.auth;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.dependency.DependencyException;

public class SmsSendException extends DependencyException {

    public SmsSendException() {
        super(ErrorCodes.SMS_SEND_FAILED, "发送短信验证码失败");
    }
}
