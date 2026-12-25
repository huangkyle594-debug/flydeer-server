package com.flydeer.common.exception.request;

import com.flydeer.common.exception.AppException;

/**
 * Client request error. Default HTTP 400.
 */
public class RequestException extends AppException {

    public RequestException(int code, String message) {
        super(code, 400, message);
    }

    protected RequestException(int code, int httpStatus, String message) {
        super(code, httpStatus, message);
    }
}
