package com.flydeer.common.exception.frequency;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.ratelimit.RateLimitException;

public class LoginFrequencyException extends RateLimitException {

    public LoginFrequencyException() {
        super(ErrorCodes.LOGIN_RATE_LIMITED, "登陆频繁，请稍后再试");
    }
}
