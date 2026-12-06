package com.flydeer.common.exception.business;

import com.flydeer.common.exception.ErrorCodes;

public class PhoneAlreadyBindException extends BusinessException {
    public PhoneAlreadyBindException() {
        super(ErrorCodes.PHONE_ALREADY_BIND, "已绑定手机号禁止换绑");
    }
}
