package com.flydeer.common.exception.business;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.notfound.NotFoundException;

public class DelegateNotFoundException extends NotFoundException {

    public DelegateNotFoundException() {
        super(ErrorCodes.DELEGATE_NOT_FOUND, ErrorMessages.DELEGATE_NOT_FOUND);
    }
}
