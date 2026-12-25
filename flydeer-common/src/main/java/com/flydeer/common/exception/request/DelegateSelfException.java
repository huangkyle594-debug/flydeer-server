package com.flydeer.common.exception.request;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.rule.BusinessRuleException;

public class DelegateSelfException extends BusinessRuleException {

    public DelegateSelfException() {
        super(ErrorCodes.DELEGATE_SELF, "不能授权给自己");
    }
}
