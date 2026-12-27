package com.flydeer.common.exception.notfound;

import com.flydeer.common.constants.HttpStatusCodes;
import com.flydeer.common.exception.AppException;

/**
 * Resource is missing or not reachable for the caller. HTTP 404.
 */
public class NotFoundException extends AppException {

    public NotFoundException(int code, String message) {
        super(code, HttpStatusCodes.NOT_FOUND, message);
    }
}
