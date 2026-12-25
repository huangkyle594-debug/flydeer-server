package com.flydeer.api.user;

import com.flydeer.api.user.mapping.AuthorizationMapping;
import com.flydeer.common.exception.auth.*;
import com.flydeer.common.exception.business.UserInvalidException;
import com.flydeer.common.exception.business.UserNotFoundException;
import com.flydeer.common.exception.frequency.LoginFrequencyException;
import com.flydeer.common.exception.frequency.SmsFrequencyException;
import com.flydeer.contract.user.AuthorizationApi;
import com.flydeer.contract.user.enums.UserVerifiedStatusEnum;
import com.flydeer.contract.user.request.*;
import com.flydeer.contract.user.vo.JwtTokenVO;
import com.flydeer.contract.user.vo.OauthUrlVO;
import com.flydeer.repository.mysql.dto.UserInfoDTO;
import com.flydeer.service.oauth.JwtTokenService;
import com.flydeer.service.oauth.OauthService;
import com.flydeer.service.oauth.model.AccessTokenClaims;
import com.flydeer.service.oauth.model.OauthUserRecord;
import com.flydeer.service.options.user.UserOptions;
import com.flydeer.service.sms.SmsVerifyService;
import com.flydeer.service.user.UserService;
import com.flydeer.service.user.utils.RateLimitUtils;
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
    private final RateLimitUtils rateLimiter;

    @Override
    public void sendSmsCode(@Valid SendSmsCodeRequest request) throws SmsFrequencyException, SmsSendException {
        rateLimiter.checkSms(request.getPhone(), request.getIp());
        smsVerifyService.sendVerifyCode(request.getPhone());
    }

    @Override
    public JwtTokenVO loginBySms(@Valid SmsLoginRequest request)
            throws LoginFrequencyException, SmsVerifyException, UserInvalidException, TokenIssueException {
        rateLimiter.checkLogin("sms:" + request.getPhone() + ":" + request.getIp());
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

    private static boolean isVerified(UserInfoDTO user) {
        return user.getVerified() != null && user.getVerified().equals(UserVerifiedStatusEnum.VERIFIED.getCode());
    }
}
