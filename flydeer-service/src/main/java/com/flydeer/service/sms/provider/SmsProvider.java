package com.flydeer.service.sms.provider;

import com.flydeer.common.exception.auth.SmsSendException;
import com.flydeer.common.exception.auth.SmsVerifyException;

import java.util.concurrent.ExecutionException;

public interface SmsProvider {

    void sendVerifyCode(String phone) throws SmsSendException, ExecutionException, InterruptedException;

    void checkVerifyCode(String phone, String code) throws SmsVerifyException, ExecutionException, InterruptedException;

}
