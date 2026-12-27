package com.flydeer.controller;

import com.flydeer.common.constants.ApiPaths;
import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.auth.SmsSendException;
import com.flydeer.common.exception.auth.SmsVerifyException;
import com.flydeer.common.exception.auth.TokenIssueException;
import com.flydeer.common.exception.business.BindPhoneExceedException;
import com.flydeer.common.exception.business.PhoneAlreadyBindException;
import com.flydeer.common.exception.business.PhoneChannelOperateException;
import com.flydeer.common.exception.business.UserInvalidException;
import com.flydeer.common.exception.business.UserNotFoundException;
import com.flydeer.common.exception.request.BadRequestException;
import com.flydeer.contract.common.request.ApiRequest;
import com.flydeer.contract.common.response.ApiResult;
import com.flydeer.contract.user.UserProfileApi;
import com.flydeer.contract.user.request.BindPhoneRequest;
import com.flydeer.contract.user.request.SendSmsCodeRequest;
import com.flydeer.contract.user.request.UpdateProfileRequest;
import com.flydeer.contract.user.vo.JwtTokenVO;
import com.flydeer.contract.user.vo.ProfileUpdateVO;
import com.flydeer.contract.user.vo.UserProfileVO;
import com.flydeer.controller.web.AuthCheck;
import com.flydeer.controller.web.AuthCookieSupport;
import com.flydeer.controller.web.AuthRequiredLevel;
import com.flydeer.controller.web.AuthResolveLevel;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping(ApiPaths.USERS)
public class UserController {

    private final UserProfileApi userProfileApi;
    private final AuthCookieSupport authCookieSupport;

    @GetMapping(ApiPaths.USERS_ME)
    public ApiResult<UserProfileVO> me(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) @Valid
                    ApiRequest request)
            throws UserNotFoundException, UserInvalidException, NeedVerifyException {
        return ApiResult.ok(userProfileApi.me(request));
    }

    @PatchMapping(ApiPaths.USERS_ME)
    public ApiResult<ProfileUpdateVO> updateProfile(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.VERIFIED) @Valid @RequestBody
                    UpdateProfileRequest request,
            HttpServletResponse response)
            throws UserNotFoundException, UserInvalidException, NeedVerifyException, BadRequestException,
                    TokenIssueException {
        ProfileUpdateVO updated = userProfileApi.updateProfile(request);
        if (updated.getRefreshToken() != null) {
            JwtTokenVO tokens = new JwtTokenVO();
            tokens.setAccessToken(updated.getAccessToken());
            tokens.setRefreshToken(updated.getRefreshToken());
            authCookieSupport.writeRefreshCookie(response, tokens);
        }
        return ApiResult.ok(new ProfileUpdateVO(updated.getProfile(), updated.getAccessToken(), null));
    }

    @PostMapping(ApiPaths.USERS_ME_PHONE_CODES)
    public ApiResult<Void> sendBindPhoneCode(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) @Valid @RequestBody
                    SendSmsCodeRequest request)
            throws SmsSendException {
        userProfileApi.sendBindPhoneCode(request);
        return ApiResult.ok();
    }

    @PutMapping(ApiPaths.USERS_ME_PHONE)
    public ApiResult<JwtTokenVO> bindPhone(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) @Valid @RequestBody
                    BindPhoneRequest request,
            HttpServletResponse response)
            throws UserNotFoundException, SmsVerifyException, UserInvalidException, BindPhoneExceedException,
                    PhoneChannelOperateException, NeedVerifyException, TokenIssueException, PhoneAlreadyBindException {
        JwtTokenVO token = userProfileApi.bindPhone(request);
        authCookieSupport.writeRefreshCookie(response, token);
        return ApiResult.ok(token.clearRefreshToken());
    }

    @DeleteMapping(ApiPaths.USERS_ME)
    public ApiResult<Void> cancel(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) @Valid
                    ApiRequest request,
            HttpServletResponse response)
            throws UserNotFoundException {
        userProfileApi.cancel(request);
        authCookieSupport.clearRefreshCookie(response);
        return ApiResult.ok();
    }
}
