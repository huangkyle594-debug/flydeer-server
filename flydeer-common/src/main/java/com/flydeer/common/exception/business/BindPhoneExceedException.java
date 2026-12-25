package com.flydeer.common.exception.business;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;

public class BindPhoneExceedException extends ConflictException {

    public BindPhoneExceedException() {
        super(ErrorCodes.PHONE_BIND_CONFLICT, "手机号每种类型账号最多绑定一个");
    }
}
