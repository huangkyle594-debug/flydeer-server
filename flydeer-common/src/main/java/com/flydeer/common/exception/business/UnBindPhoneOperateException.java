package com.flydeer.common.exception.business;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.rule.BusinessRuleException;

public class UnBindPhoneOperateException extends BusinessRuleException {

    public UnBindPhoneOperateException() {
        super(ErrorCodes.PHONE_NOT_BOUND, ErrorMessages.PHONE_NOT_BOUND);
    }
}
