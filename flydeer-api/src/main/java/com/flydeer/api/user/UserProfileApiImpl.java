package com.flydeer.api.user;

import com.flydeer.api.auth.mapping.AuthorizationMapping;
import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.auth.SmsSendException;
import com.flydeer.common.exception.auth.SmsVerifyException;
import com.flydeer.common.exception.auth.TokenIssueException;
import com.flydeer.common.exception.business.*;
import com.flydeer.common.exception.request.BadRequestException;
import com.flydeer.contract.common.request.ApiRequest;
import com.flydeer.contract.user.UserProfileApi;
import com.flydeer.contract.user.enums.UserVerifiedStatusEnum;
import com.flydeer.contract.user.request.BindPhoneRequest;
import com.flydeer.contract.user.request.SendSmsCodeRequest;
import com.flydeer.contract.user.request.UpdateProfileRequest;
import com.flydeer.contract.user.vo.JwtTokenVO;
import com.flydeer.contract.user.vo.ProfileUpdateVO;
import com.flydeer.contract.user.vo.UserProfileVO;
import com.flydeer.repository.mysql.dto.UserInfoDTO;
import com.flydeer.service.auth.jwt.AccessTokenClaims;
import com.flydeer.service.auth.jwt.JwtTokenService;
import com.flydeer.service.options.user.UserOptions;
import com.flydeer.service.sms.SmsVerifyService;
import com.flydeer.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserProfileApiImpl implements UserProfileApi {

    private final UserService userService;
    private final SmsVerifyService smsVerifyService;
    private final JwtTokenService jwtTokenService;

    @Override
    public UserProfileVO me(@Valid ApiRequest request)
            throws UserNotFoundException, UserInvalidException, NeedVerifyException {
        UserInfoDTO user =
                userService.queryUser(request.getUserId(), UserOptions.option().requireActive());
        return toProfile(user);
    }

    @Override
    public ProfileUpdateVO updateProfile(@Valid UpdateProfileRequest request)
            throws UserNotFoundException, UserInvalidException, NeedVerifyException, BadRequestException,
                    TokenIssueException {
        UserInfoDTO before =
                userService.queryUser(request.getUserId(), UserOptions.option().requireActive());
        UserInfoDTO user = userService.updateProfile(
                request.getUserId(), request.getName(), request.getAvatarUrl(), request.getBio());
        String accessToken = null;
        String refreshToken = null;
        if (request.getName() != null && !user.getName().equals(before.getName())) {
            JwtTokenVO token = AuthorizationMapping.INSTANCE.jwtToken(jwtTokenService.issue(
                    AccessTokenClaims.of(user.getId(), user.getName(), isVerified(user), user.getStatus())));
            accessToken = token.getAccessToken();
            refreshToken = token.getRefreshToken();
        }
        return new ProfileUpdateVO(toProfile(user), accessToken, refreshToken);
    }

    @Override
    public void sendBindPhoneCode(@Valid SendSmsCodeRequest request) throws SmsSendException {
        smsVerifyService.sendVerifyCode(request.getPhone());
    }

    @Override
    public JwtTokenVO bindPhone(@Valid BindPhoneRequest request)
            throws UserNotFoundException, SmsVerifyException, BindPhoneExceedException, PhoneChannelOperateException,
                    UserInvalidException, NeedVerifyException, TokenIssueException, PhoneAlreadyBindException {
        smsVerifyService.checkVerifyCode(request.getPhone(), request.getCode());
        UserInfoDTO user = userService.bindPhone(request.getUserId(), request.getPhone());
        return AuthorizationMapping.INSTANCE.jwtToken(
                jwtTokenService.issue(AccessTokenClaims.of(user.getId(), user.getName(), true, user.getStatus())));
    }

    @Override
    public void cancel(@Valid ApiRequest request) throws UserNotFoundException {
        userService.deleteUser(request.getUserId());
    }

    private static boolean isVerified(UserInfoDTO user) {
        return UserVerifiedStatusEnum.VERIFIED.getCode().equals(user.getVerified());
    }

    private static UserProfileVO toProfile(UserInfoDTO user) {
        return new UserProfileVO(
                user.getId(),
                user.getChannel(),
                user.getName(),
                user.getAvatarUrl(),
                user.getBio(),
                isVerified(user),
                user.getPhone());
    }
}
