package com.flydeer.common.exception.request;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.rule.BusinessRuleException;

public class DelegateSelfException extends BusinessRuleException {

    public DelegateSelfException() {
        super(ErrorCodes.DELEGATE_SELF, ErrorMessages.DELEGATE_SELF);
    }
}
