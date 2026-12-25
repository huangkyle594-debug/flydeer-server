package com.flydeer.contract.user;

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
import com.flydeer.contract.user.request.OauthCallbackRequest;
import com.flydeer.contract.user.request.OauthLoginRequest;
import com.flydeer.contract.user.request.RefreshTokenRequest;
import com.flydeer.contract.user.request.SendSmsCodeRequest;
import com.flydeer.contract.user.request.SmsLoginRequest;
import com.flydeer.contract.user.vo.JwtTokenVO;
import com.flydeer.contract.user.vo.OauthUrlVO;

public interface AuthorizationApi {

    void sendSmsCode(SendSmsCodeRequest request) throws SmsSendException;

    JwtTokenVO loginBySms(SmsLoginRequest request) throws SmsVerifyException, UserInvalidException, TokenIssueException;

    OauthUrlVO oauthLoginUrl(OauthLoginRequest request) throws OauthUrlBuildException;

    JwtTokenVO oauthCallback(OauthCallbackRequest request)
            throws OauthValidateException, OauthExchangeException, UserInvalidException, TokenIssueException;

    JwtTokenVO refresh(RefreshTokenRequest request)
            throws RefreshTokenParseException, UserNotFoundException, UserInvalidException, NeedVerifyException,
                    TokenIssueException;

    /**
     * Server-side logout hook. Refresh cookie clearing stays in the HTTP layer.
     */
    void logout();
}
