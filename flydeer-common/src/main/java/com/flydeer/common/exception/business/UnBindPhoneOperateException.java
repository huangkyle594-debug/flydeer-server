package com.flydeer.common.exception.business;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.rule.BusinessRuleException;

public class UnBindPhoneOperateException extends BusinessRuleException {

    public UnBindPhoneOperateException() {
        super(ErrorCodes.PHONE_NOT_BOUND, "未绑定手机号实名不能完成此操作");
    }
}
