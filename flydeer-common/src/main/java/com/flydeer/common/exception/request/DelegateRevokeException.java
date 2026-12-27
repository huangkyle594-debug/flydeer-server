package com.flydeer.common.exception.request;

import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.common.exception.ErrorCodes;

public class DelegateRevokeException extends BadRequestException {

    public DelegateRevokeException() {
        super(ErrorCodes.DELEGATE_RELATION_REQUIRED, ValidationMessages.RELATION_REQUIRED);
    }
}
