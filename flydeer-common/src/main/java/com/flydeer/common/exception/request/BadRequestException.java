package com.flydeer.common.exception.request;

import com.flydeer.common.exception.ErrorCodes;

public class BadRequestException extends RequestException {

    public BadRequestException(int code, String message) {
        super(code, message);
    }

    public BadRequestException(String message) {
        super(ErrorCodes.BAD_REQUEST, message);
    }
}
