package com.flydeer.controller;

import com.flydeer.common.exception.auth.NeedLoginException;
import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.auth.OauthExchangeException;
import com.flydeer.common.exception.auth.OauthUrlBuildException;
import com.flydeer.common.exception.auth.OauthValidateException;
import com.flydeer.common.exception.auth.RefreshTokenParseException;
import com.flydeer.common.exception.auth.SmsSendException;
import com.flydeer.common.exception.auth.SmsVerifyException;
import com.flydeer.common.exception.auth.TokenIssueException;
import com.flydeer.common.exception.business.UserInvalidException;
import com.flydeer.common.exception.business.UserNotFoundException;
import com.flydeer.common.exception.request.OauthProviderInvalidException;
import com.flydeer.contract.common.request.ApiRequest;
import com.flydeer.contract.common.response.ApiResult;
import com.flydeer.contract.user.AuthorizationApi;
import com.flydeer.contract.user.enums.LoginChannelEnum;
import com.flydeer.contract.user.request.OauthCallbackRequest;
import com.flydeer.contract.user.request.OauthLoginRequest;
import com.flydeer.contract.user.request.RefreshTokenRequest;
import com.flydeer.contract.user.request.SendSmsCodeRequest;
import com.flydeer.contract.user.request.SmsLoginRequest;
import com.flydeer.contract.user.vo.JwtTokenVO;
import com.flydeer.contract.user.vo.OauthUrlVO;
import com.flydeer.controller.web.AuthCheck;
import com.flydeer.controller.web.AuthCookieSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.AllArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthorizationApi authorizationApi;
    private final AuthCookieSupport authCookieSupport;

    @PostMapping("/sms/codes")
    public ApiResult<Void> sendSms(@AuthCheck @RequestBody SendSmsCodeRequest request) throws SmsSendException {
        authorizationApi.sendSmsCode(request);
        return ApiResult.ok();
    }

    @PostMapping("/sms/sessions")
    public ApiResult<JwtTokenVO> smsLogin(@AuthCheck @RequestBody SmsLoginRequest request, HttpServletResponse response)
            throws SmsVerifyException, UserInvalidException, TokenIssueException {
        JwtTokenVO tokens = authorizationApi.loginBySms(request);
        authCookieSupport.writeRefreshCookie(response, tokens);
        return ApiResult.ok(tokens.clearRefreshToken());
    }

    @GetMapping("/oauth/{provider}")
    public ApiResult<OauthUrlVO> authorize(@AuthCheck ApiRequest apiRequest, @PathVariable("provider") String provider)
            throws OauthProviderInvalidException, OauthUrlBuildException {
        OauthLoginRequest request = new OauthLoginRequest(apiRequest);
        request.setChannel(LoginChannelEnum.requireOauthProvider(provider));
        return ApiResult.ok(authorizationApi.oauthLoginUrl(request));
    }

    @GetMapping("/oauth/{provider}/callback")
    public void callback(
            @AuthCheck ApiRequest apiRequest,
            @PathVariable("provider") String provider,
            @RequestParam("code") String code,
            @RequestParam("state") String state,
            HttpServletResponse response)
            throws IOException, OauthProviderInvalidException, OauthValidateException, OauthExchangeException,
                    UserInvalidException, TokenIssueException {
        OauthCallbackRequest request = new OauthCallbackRequest(apiRequest);
        request.setChannel(LoginChannelEnum.requireOauthProvider(provider));
        request.setCode(code);
        request.setState(state);
        JwtTokenVO tokens = authorizationApi.oauthCallback(request);
        authCookieSupport.writeRefreshCookie(response, tokens);
        response.sendRedirect(authCookieSupport.buildOauthSuccessRedirect(tokens.getAccessToken()));
    }

    @PostMapping("/sessions/refresh")
    public ApiResult<JwtTokenVO> refresh(
            @AuthCheck ApiRequest apiRequest, HttpServletRequest request, HttpServletResponse response)
            throws RefreshTokenParseException, UserNotFoundException, UserInvalidException, NeedLoginException,
                    NeedVerifyException, TokenIssueException {
        String refresh = authCookieSupport.readRefreshCookie(request);
        if (!StringUtils.hasText(refresh)) {
            throw new NeedLoginException();
        }
        RefreshTokenRequest refreshRequest = new RefreshTokenRequest(apiRequest);
        refreshRequest.setRefreshToken(refresh);
        JwtTokenVO tokens = authorizationApi.refresh(refreshRequest);
        authCookieSupport.writeRefreshCookie(response, tokens);
        return ApiResult.ok(tokens.clearRefreshToken());
    }

    @DeleteMapping("/sessions/current")
    public ApiResult<Void> logout(HttpServletResponse response) {
        authorizationApi.logout();
        authCookieSupport.clearRefreshCookie(response);
        return ApiResult.ok();
    }
}
