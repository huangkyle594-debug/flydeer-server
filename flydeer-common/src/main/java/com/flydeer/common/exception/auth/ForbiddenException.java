package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.HttpStatusCodes;
import com.flydeer.common.exception.AppException;

/**
 * Caller is authenticated but not allowed. HTTP 403.
 */
public class ForbiddenException extends AppException {

    public ForbiddenException(int code, String message) {
        super(code, HttpStatusCodes.FORBIDDEN, message);
    }
}
