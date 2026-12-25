package com.flydeer.common.exception.business;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;

public class PhoneAlreadyBindException extends ConflictException {

    public PhoneAlreadyBindException() {
        super(ErrorCodes.PHONE_ALREADY_BOUND, "已绑定手机号禁止换绑");
    }
}
