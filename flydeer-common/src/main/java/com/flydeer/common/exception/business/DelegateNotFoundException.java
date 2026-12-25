package com.flydeer.common.exception.business;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.notfound.NotFoundException;

public class DelegateNotFoundException extends NotFoundException {

    public DelegateNotFoundException() {
        super(ErrorCodes.DELEGATE_NOT_FOUND, "授权记录不存在");
    }
}
