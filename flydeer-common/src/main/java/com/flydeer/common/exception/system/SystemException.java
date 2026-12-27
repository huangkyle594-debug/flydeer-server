package com.flydeer.common.exception.system;

import com.flydeer.common.constants.HttpStatusCodes;
import com.flydeer.common.exception.AppException;

/**
 * Internal server failure. HTTP 500.
 */
public class SystemException extends AppException {

    public SystemException(int code, String message) {
        super(code, HttpStatusCodes.INTERNAL_SERVER_ERROR, message);
    }
}
