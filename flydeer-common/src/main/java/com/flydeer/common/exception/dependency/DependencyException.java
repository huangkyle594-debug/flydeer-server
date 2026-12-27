package com.flydeer.common.exception.dependency;

import com.flydeer.common.constants.HttpStatusCodes;
import com.flydeer.common.exception.AppException;

/**
 * Downstream dependency failed. Default HTTP 502.
 */
public class DependencyException extends AppException {

    public DependencyException(int code, String message) {
        super(code, HttpStatusCodes.BAD_GATEWAY, message);
    }

    protected DependencyException(int code, int httpStatus, String message) {
        super(code, httpStatus, message);
    }
}
