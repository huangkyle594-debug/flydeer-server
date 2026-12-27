package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.HttpStatusCodes;
import com.flydeer.common.exception.AppException;

/**
 * Caller is not authenticated. HTTP 401.
 */
public class UnauthorizedException extends AppException {

    public UnauthorizedException(int code, String message) {
        super(code, HttpStatusCodes.UNAUTHORIZED, message);
    }
}
