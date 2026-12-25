package com.flydeer.common.exception.auth;

import com.flydeer.common.exception.AppException;

/**
 * Caller is authenticated but not allowed. HTTP 403.
 */
public class ForbiddenException extends AppException {

    public ForbiddenException(int code, String message) {
        super(code, 403, message);
    }
}
