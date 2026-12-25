package com.flydeer.api.auth;

import com.flydeer.api.auth.mapping.AuthorizationMapping;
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
import com.flydeer.contract.user.AuthorizationApi;
import com.flydeer.contract.user.enums.UserVerifiedStatusEnum;
import com.flydeer.contract.user.request.OauthCallbackRequest;
import com.flydeer.contract.user.request.OauthLoginRequest;
import com.flydeer.contract.user.request.RefreshTokenRequest;
import com.flydeer.contract.user.request.SendSmsCodeRequest;
import com.flydeer.contract.user.request.SmsLoginRequest;
import com.flydeer.contract.user.vo.JwtTokenVO;
import com.flydeer.contract.user.vo.OauthUrlVO;
import com.flydeer.repository.mysql.dto.UserInfoDTO;
import com.flydeer.service.auth.jwt.AccessTokenClaims;
import com.flydeer.service.auth.jwt.JwtTokenService;
import com.flydeer.service.oauth.OauthService;
import com.flydeer.service.oauth.model.OauthUserRecord;
import com.flydeer.service.options.user.UserOptions;
import com.flydeer.service.sms.SmsVerifyService;
import com.flydeer.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthorizationApiImpl implements AuthorizationApi {

    private final SmsVerifyService smsVerifyService;
    private final UserService userService;
    private final JwtTokenService jwtTokenService;
    private final OauthService oauthService;

    @Override
    public void sendSmsCode(@Valid SendSmsCodeRequest request) throws SmsSendException {
        smsVerifyService.sendVerifyCode(request.getPhone());
    }

    @Override
    public JwtTokenVO loginBySms(@Valid SmsLoginRequest request)
            throws SmsVerifyException, UserInvalidException, TokenIssueException {
        smsVerifyService.checkVerifyCode(request.getPhone(), request.getCode());
        UserInfoDTO user = userService.loginOrRegisterPhone(request.getPhone());
        return AuthorizationMapping.INSTANCE.jwtToken(jwtTokenService.issue(
                AccessTokenClaims.of(user.getId(), user.getName(), isVerified(user), user.getStatus())));
    }

    @Override
    public OauthUrlVO oauthLoginUrl(@Valid OauthLoginRequest request) throws OauthUrlBuildException {
        return AuthorizationMapping.INSTANCE.oauthUrl(oauthService.buildAuthorizeUrl(request.getChannel()));
    }

    @Override
    public JwtTokenVO oauthCallback(@Valid OauthCallbackRequest request)
            throws OauthValidateException, OauthExchangeException, UserInvalidException, TokenIssueException {
        oauthService.validateState(request.getChannel(), request.getState());
        OauthUserRecord info = oauthService.exchange(request.getChannel(), request.getCode());
        UserInfoDTO user = userService.loginOrRegisterOauth(request.getChannel(), info);
        return AuthorizationMapping.INSTANCE.jwtToken(jwtTokenService.issue(
                AccessTokenClaims.of(user.getId(), user.getName(), isVerified(user), user.getStatus())));
    }

    @Override
    public JwtTokenVO refresh(@Valid RefreshTokenRequest request)
            throws RefreshTokenParseException, UserNotFoundException, UserInvalidException, NeedVerifyException,
                    TokenIssueException {
        long userId = jwtTokenService.parseRefreshToken(request.getRefreshToken());
        // Refresh re-reads DB status so disable takes effect at latest on token rotation.
        UserInfoDTO user = userService.queryUser(userId, UserOptions.option().requireActive());
        return AuthorizationMapping.INSTANCE.jwtToken(jwtTokenService.issue(
                AccessTokenClaims.of(user.getId(), user.getName(), isVerified(user), user.getStatus())));
    }

    @Override
    public void logout() {
        // Refresh tokens are cookie-only today; HTTP layer clears the cookie.
    }

    private static boolean isVerified(UserInfoDTO user) {
        return user.getVerified() != null && user.getVerified().equals(UserVerifiedStatusEnum.VERIFIED.getCode());
    }
}
