package com.flydeer.common.exception.ratelimit;

import com.flydeer.common.constants.HttpStatusCodes;
import com.flydeer.common.exception.AppException;

/**
 * Rate limit or quota exceeded. HTTP 429.
 */
public class RateLimitException extends AppException {

    public RateLimitException(int code, String message) {
        super(code, HttpStatusCodes.TOO_MANY_REQUESTS, message);
    }
}
