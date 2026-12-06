package com.flydeer.controller.controller;

import com.flydeer.controller.enums.AuthRequiredLevel;
import com.flydeer.controller.enums.AuthResolveLevel;
import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.auth.SmsSendException;
import com.flydeer.common.exception.auth.SmsVerifyException;
import com.flydeer.common.exception.auth.TokenIssueException;
import com.flydeer.common.exception.business.*;
import com.flydeer.common.exception.frequency.SmsFrequencyException;
import com.flydeer.common.utils.IpUtils;
import com.flydeer.contract.common.request.ApiRequest;
import com.flydeer.contract.common.response.ApiResult;
import com.flydeer.contract.user.AuthorizationApi;
import com.flydeer.contract.user.UserMangeApi;
import com.flydeer.contract.user.request.BindPhoneRequest;
import com.flydeer.contract.user.request.SendSmsCodeRequest;
import com.flydeer.contract.user.request.UpdateUserNameRequest;
import com.flydeer.contract.user.vo.JwtTokenVO;
import com.flydeer.contract.user.vo.UserProfileVO;
import com.flydeer.controller.aop.AuthCheck;
import com.flydeer.controller.utils.AuthCookieUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserMangeApi userMangeApi;
    private final AuthorizationApi authorizationApi;
    private final AuthCookieUtils authCookieUtils;

    @GetMapping("/me")
    public ApiResult<UserProfileVO> me(
        @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) ApiRequest request)
        throws UserNotFoundException, UserInvalidException, NeedVerifyException {

        return ApiResult.ok(userMangeApi.me(request));
    }

    @PostMapping("/me/name")
    public ApiResult<JwtTokenVO> updateName(
        @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.VERIFIED)
        @RequestBody UpdateUserNameRequest request,
        HttpServletResponse response)
        throws UserNotFoundException, UserInvalidException, NeedVerifyException, TokenIssueException {

        JwtTokenVO token = userMangeApi.updateName(request);
        authCookieUtils.writeRefreshCookie(response, token);
        return ApiResult.ok(token.clearRefreshToken());
    }

    @PostMapping("/me/phone/send")
    public ApiResult<Void> sendSms(
        @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED)
        @RequestBody SendSmsCodeRequest request,
        HttpServletRequest http)
        throws SmsFrequencyException, SmsSendException {

        request.setIp(IpUtils.clientIp(http));
        authorizationApi.sendSmsCode(request);
        return ApiResult.ok();
    }

    @PostMapping("/me/phone/bind")
    public ApiResult<JwtTokenVO> bindPhone(
        @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED)
        @RequestBody BindPhoneRequest request,
        HttpServletResponse response)
        throws UserNotFoundException, SmsVerifyException, UserInvalidException,
        BindPhoneExceedException, PhoneChannelOperateException, NeedVerifyException, TokenIssueException, PhoneAlreadyBindException {

        JwtTokenVO token = userMangeApi.bindPhone(request);
        authCookieUtils.writeRefreshCookie(response, token);
        return ApiResult.ok(token.clearRefreshToken());
    }

    @PostMapping("/me/cancel")
    public ApiResult<Void> cancel(
        @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) ApiRequest request,
        HttpServletResponse response)
        throws UserNotFoundException {

        userMangeApi.cancel(request);
        authCookieUtils.clearRefreshCookie(response);
        return ApiResult.ok();
    }

    @PostMapping("/me/logout")
    public ApiResult<Void> logout(
        @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) ApiRequest request,
        HttpServletResponse response) {

        authCookieUtils.clearRefreshCookie(response);
        return ApiResult.ok();
    }
}
