package com.flydeer.common.exception.rule;

import com.flydeer.common.exception.AppException;

/**
 * Request is well-formed but violates a business rule. HTTP 422.
 */
public class BusinessRuleException extends AppException {

    public BusinessRuleException(int code, String message) {
        super(code, 422, message);
    }
}
