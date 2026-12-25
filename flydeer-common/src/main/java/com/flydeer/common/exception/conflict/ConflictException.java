package com.flydeer.common.exception.conflict;

import com.flydeer.common.exception.AppException;

/**
 * Duplicate resource, optimistic lock, or illegal state transition. HTTP 409.
 */
public class ConflictException extends AppException {

    public ConflictException(int code, String message) {
        super(code, 409, message);
    }
}
