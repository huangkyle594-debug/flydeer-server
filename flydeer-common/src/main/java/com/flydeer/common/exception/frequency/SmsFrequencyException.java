package com.flydeer.common.exception.frequency;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.ratelimit.RateLimitException;

public class SmsFrequencyException extends RateLimitException {

    public SmsFrequencyException() {
        super(ErrorCodes.SMS_RATE_LIMITED, "短信验证码发送频繁，请稍后再试");
    }
}
