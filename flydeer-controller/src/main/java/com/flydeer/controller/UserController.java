package com.flydeer.controller;

import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.auth.SmsSendException;
import com.flydeer.common.exception.auth.SmsVerifyException;
import com.flydeer.common.exception.auth.TokenIssueException;
import com.flydeer.common.exception.business.BindPhoneExceedException;
import com.flydeer.common.exception.business.PhoneAlreadyBindException;
import com.flydeer.common.exception.business.PhoneChannelOperateException;
import com.flydeer.common.exception.business.UserInvalidException;
import com.flydeer.common.exception.business.UserNotFoundException;
import com.flydeer.contract.common.request.ApiRequest;
import com.flydeer.contract.common.response.ApiResult;
import com.flydeer.contract.user.AuthorizationApi;
import com.flydeer.contract.user.UserManageApi;
import com.flydeer.contract.user.request.BindPhoneRequest;
import com.flydeer.contract.user.request.SendSmsCodeRequest;
import com.flydeer.contract.user.request.UpdateUserNameRequest;
import com.flydeer.contract.user.vo.JwtTokenVO;
import com.flydeer.contract.user.vo.UserProfileVO;
import com.flydeer.controller.web.AuthCheck;
import com.flydeer.controller.web.AuthCookieSupport;
import com.flydeer.controller.web.AuthRequiredLevel;
import com.flydeer.controller.web.AuthResolveLevel;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserManageApi userManageApi;
    private final AuthorizationApi authorizationApi;
    private final AuthCookieSupport authCookieSupport;

    @GetMapping("/me")
    public ApiResult<UserProfileVO> me(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) ApiRequest request)
            throws UserNotFoundException, UserInvalidException, NeedVerifyException {
        return ApiResult.ok(userManageApi.me(request));
    }

    @PostMapping("/me/name")
    public ApiResult<JwtTokenVO> updateName(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    UpdateUserNameRequest request,
            HttpServletResponse response)
            throws UserNotFoundException, UserInvalidException, NeedVerifyException, TokenIssueException {
        JwtTokenVO token = userManageApi.updateName(request);
        authCookieSupport.writeRefreshCookie(response, token);
        return ApiResult.ok(token.clearRefreshToken());
    }

    @PostMapping("/me/phone/send")
    public ApiResult<Void> sendSms(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) @RequestBody
                    SendSmsCodeRequest request)
            throws SmsSendException {
        authorizationApi.sendSmsCode(request);
        return ApiResult.ok();
    }

    @PostMapping("/me/phone/bind")
    public ApiResult<JwtTokenVO> bindPhone(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) @RequestBody
                    BindPhoneRequest request,
            HttpServletResponse response)
            throws UserNotFoundException, SmsVerifyException, UserInvalidException, BindPhoneExceedException,
                    PhoneChannelOperateException, NeedVerifyException, TokenIssueException, PhoneAlreadyBindException {
        JwtTokenVO token = userManageApi.bindPhone(request);
        authCookieSupport.writeRefreshCookie(response, token);
        return ApiResult.ok(token.clearRefreshToken());
    }

    @PostMapping("/me/cancel")
    public ApiResult<Void> cancel(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) ApiRequest request,
            HttpServletResponse response)
            throws UserNotFoundException {
        userManageApi.cancel(request);
        authCookieSupport.clearRefreshCookie(response);
        return ApiResult.ok();
    }
}
