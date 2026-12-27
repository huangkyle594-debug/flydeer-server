package com.flydeer.common.exception.business;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.rule.BusinessRuleException;

public class PhoneChannelOperateException extends BusinessRuleException {

    public PhoneChannelOperateException() {
        super(ErrorCodes.PHONE_CHANNEL_OPERATE, ErrorMessages.PHONE_CHANNEL_OPERATE);
    }
}
