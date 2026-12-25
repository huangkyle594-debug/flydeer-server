package com.flydeer.contract.user;

import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.auth.SmsSendException;
import com.flydeer.common.exception.auth.SmsVerifyException;
import com.flydeer.common.exception.auth.TokenIssueException;
import com.flydeer.common.exception.business.*;
import com.flydeer.common.exception.request.BadRequestException;
import com.flydeer.contract.common.request.ApiRequest;
import com.flydeer.contract.user.request.BindPhoneRequest;
import com.flydeer.contract.user.request.SendSmsCodeRequest;
import com.flydeer.contract.user.request.UpdateProfileRequest;
import com.flydeer.contract.user.vo.JwtTokenVO;
import com.flydeer.contract.user.vo.ProfileUpdateVO;
import com.flydeer.contract.user.vo.UserProfileVO;

public interface UserProfileApi {

    UserProfileVO me(ApiRequest request) throws UserNotFoundException, UserInvalidException, NeedVerifyException;

    ProfileUpdateVO updateProfile(UpdateProfileRequest request)
            throws UserNotFoundException, UserInvalidException, NeedVerifyException, BadRequestException,
                    TokenIssueException;

    void sendBindPhoneCode(SendSmsCodeRequest request) throws SmsSendException;

    JwtTokenVO bindPhone(BindPhoneRequest request)
            throws UserNotFoundException, SmsVerifyException, UserInvalidException, BindPhoneExceedException,
                    PhoneChannelOperateException, NeedVerifyException, TokenIssueException, PhoneAlreadyBindException;

    void cancel(ApiRequest request) throws UserNotFoundException;
}
