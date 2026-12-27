package com.flydeer.service.user;

import com.flydeer.common.config.PhoneConfig;
import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.constants.HttpConstants;
import com.flydeer.common.constants.UserConstants;
import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.business.*;
import com.flydeer.common.exception.request.BadRequestException;
import com.flydeer.common.utils.PhoneNumberUtils;
import com.flydeer.common.utils.TextUtils;
import com.flydeer.contract.user.enums.LoginChannelEnum;
import com.flydeer.contract.user.enums.UserStatusEnum;
import com.flydeer.contract.user.enums.UserVerifiedStatusEnum;
import com.flydeer.repository.mysql.dto.UserInfoDTO;
import com.flydeer.repository.mysql.repository.UserInfoRepository;
import com.flydeer.service.events.user.UserDeletedEvent;
import com.flydeer.service.events.user.UserDisabledEvent;
import com.flydeer.service.events.user.UserNameUpdatedEvent;
import com.flydeer.service.oauth.model.OauthUserRecord;
import com.flydeer.service.options.user.UserOptions;
import com.flydeer.service.user.config.UserConfig;
import java.util.Collection;
import java.util.List;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class UserService {

    private final UserInfoRepository userInfoRepository;

    private final PhoneConfig phoneConfig;

    private final UserConfig userConfig;

    private final ApplicationEventPublisher eventPublisher;

    public UserInfoDTO queryUser(Long userId, UserOptions options)
            throws UserInvalidException, UserNotFoundException, NeedVerifyException {
        UserInfoDTO user = userInfoRepository.selectById(userId);
        if (user == null) {
            throw new UserNotFoundException();
        }
        if (options.hasRequireActive()) {
            ensureActive(user);
        }
        if (options.hasRequireVerify()) {
            ensureVerify(user);
        }
        return user;
    }

    public List<UserInfoDTO> queryUsers(Collection<Long> userIds) {
        return userInfoRepository.selectByIds(userIds);
    }

    @Transactional
    public UserInfoDTO loginOrRegisterPhone(String phone) throws UserInvalidException {
        String phoneHash = PhoneNumberUtils.hashPhone(phone, phoneConfig.getPhoneHashSalt());
        UserInfoDTO exist = userInfoRepository.selectByChannelAndUid(LoginChannelEnum.PHONE, phoneHash);
        if (exist != null) {
            ensureActive(exist);
            return exist;
        }
        try {
            return userInfoRepository.insertByPhone(phone);
        } catch (DataIntegrityViolationException ex) {
            return requireExisting(LoginChannelEnum.PHONE, phoneHash);
        }
    }

    @Transactional
    public UserInfoDTO loginOrRegisterOauth(LoginChannelEnum channel, OauthUserRecord info)
            throws UserInvalidException {
        UserInfoDTO exist = userInfoRepository.selectByChannelAndUid(channel, info.getChannelUid());
        if (exist != null) {
            ensureActive(exist);
            return exist;
        }
        try {
            return userInfoRepository.insertByOauth(
                    channel,
                    info.getChannelUid(),
                    TextUtils.trimText(info.getUsername(), userConfig.getMaxNameLength()),
                    clipOrDrop(info.getAvatarUrl(), userConfig.getMaxAvatarUrlLength()),
                    clipOrDrop(info.getBio(), userConfig.getMaxBioLength()));
        } catch (DataIntegrityViolationException ex) {
            return requireExisting(channel, info.getChannelUid());
        }
    }

    private UserInfoDTO requireExisting(LoginChannelEnum channel, String channelUid) throws UserInvalidException {
        UserInfoDTO exist = userInfoRepository.selectByChannelAndUid(channel, channelUid);
        if (exist == null) {
            throw new IllegalStateException(ErrorMessages.USER_MISSING_AFTER_CONFLICT);
        }
        ensureActive(exist);
        return exist;
    }

    /**
     * Partial profile update. Null fields stay unchanged. Name change publishes {@link UserNameUpdatedEvent}.
     */
    @Transactional
    public UserInfoDTO updateProfile(Long userId, String name, String avatarUrl, String bio)
            throws UserNotFoundException, UserInvalidException, NeedVerifyException, BadRequestException {
        UserInfoDTO user =
                queryUser(userId, UserOptions.option().requireActive().requireVerify());
        UserInfoDTO dto = new UserInfoDTO();
        dto.setId(userId);
        boolean changed = false;

        if (name != null) {
            String normalized = normalizeName(name);
            if (!normalized.equals(user.getName())) {
                String oldName = user.getName();
                dto.setName(normalized);
                user.setName(normalized);
                eventPublisher.publishEvent(new UserNameUpdatedEvent(userId, oldName, normalized));
            }
            changed = true;
        }
        if (avatarUrl != null) {
            String normalized = normalizeAvatarUrl(avatarUrl);
            dto.setAvatarUrl(normalized);
            user.setAvatarUrl(normalized);
            changed = true;
        }
        if (bio != null) {
            String normalized = normalizeBio(bio);
            dto.setBio(normalized);
            user.setBio(normalized);
            changed = true;
        }
        if (!changed) {
            throw new BadRequestException(ErrorMessages.PROFILE_FIELD_REQUIRED);
        }
        userInfoRepository.update(dto);
        return user;
    }

    @Transactional
    public UserInfoDTO bindPhone(Long userId, String phone)
            throws UserNotFoundException, PhoneChannelOperateException, BindPhoneExceedException, UserInvalidException,
                    NeedVerifyException, PhoneAlreadyBindException {
        UserInfoDTO user = queryUser(userId, UserOptions.option().requireActive());
        if (StringUtils.isNotBlank(user.getPhoneHash())) {
            throw new PhoneAlreadyBindException();
        }
        ensureNotPhoneChannel(user.getChannel());
        String phoneHash = PhoneNumberUtils.hashPhone(phone, phoneConfig.getPhoneHashSalt());
        String maskedPhone = PhoneNumberUtils.maskPhone(phone);
        List<UserInfoDTO> exists = userInfoRepository.selectByPhoneHash(phoneHash);
        List<UserInfoDTO> bound = exists.stream()
                .filter(e -> user.getChannel().equals(e.getChannel()))
                .toList();
        if (!bound.isEmpty()) {
            throw new BindPhoneExceedException();
        }

        UserInfoDTO dto = new UserInfoDTO();
        dto.setId(userId);
        dto.setVerified(UserVerifiedStatusEnum.VERIFIED.getCode());
        dto.setPhone(maskedPhone);
        dto.setPhoneHash(phoneHash);
        userInfoRepository.update(dto);
        user.setVerified(UserVerifiedStatusEnum.VERIFIED.getCode());
        user.setPhone(maskedPhone);
        user.setPhoneHash(phoneHash);
        return user;
    }

    /**
     * Admin disable: set status=DISABLED and publish {@link UserDisabledEvent}.
     * Side effects (e.g. revoke delegates) are handled by async listeners.
     */
    @Transactional
    public void disableUser(Long userId) throws UserNotFoundException {
        UserInfoDTO user = userInfoRepository.selectById(userId);
        if (user == null) {
            throw new UserNotFoundException();
        }
        if (UserStatusEnum.STATUS_DISABLED.getCode().equals(user.getStatus())) {
            return;
        }
        UserInfoDTO dto = new UserInfoDTO();
        dto.setId(userId);
        dto.setStatus(UserStatusEnum.STATUS_DISABLED.getCode());
        userInfoRepository.update(dto);
        eventPublisher.publishEvent(new UserDisabledEvent(userId));
    }

    /**
     * Self-cancel: physically delete the user and publish {@link UserDeletedEvent}.
     * Side effects (e.g. delete delegate rows) are handled by async listeners.
     */
    @Transactional
    public void deleteUser(Long userId) throws UserNotFoundException {
        UserInfoDTO user = userInfoRepository.selectById(userId);
        if (user == null) {
            throw new UserNotFoundException();
        }
        userInfoRepository.deleteById(userId);
        eventPublisher.publishEvent(new UserDeletedEvent(userId));
    }

    private void ensureActive(UserInfoDTO user) throws UserInvalidException {
        if (!UserStatusEnum.STATUS_ACTIVE.getCode().equals(user.getStatus())) {
            throw new UserInvalidException();
        }
    }

    private void ensureVerify(UserInfoDTO user) throws NeedVerifyException {
        if (!UserVerifiedStatusEnum.VERIFIED.getCode().equals(user.getVerified())) {
            throw new NeedVerifyException();
        }
    }

    public void ensureNotPhoneChannel(String channel) throws PhoneChannelOperateException {
        if (LoginChannelEnum.PHONE.name().equals(channel)) {
            throw new PhoneChannelOperateException();
        }
    }

    private String normalizeName(String name) throws BadRequestException {
        if (StringUtils.isBlank(name)) {
            throw new BadRequestException(ErrorMessages.USER_NAME_REQUIRED);
        }
        String trimmed = name.trim();
        if (trimmed.length() > userConfig.getMaxNameLength()) {
            throw new BadRequestException(
                    ErrorMessages.USER_NAME_TOO_LONG_PREFIX + userConfig.getMaxNameLength() + ErrorMessages.CHAR_UNIT);
        }
        return trimmed;
    }

    private String normalizeAvatarUrl(String avatarUrl) throws BadRequestException {
        if (StringUtils.isBlank(avatarUrl)) {
            return HttpConstants.EMPTY;
        }
        String trimmed = avatarUrl.trim();
        if (trimmed.length() > userConfig.getMaxAvatarUrlLength()) {
            throw new BadRequestException(ErrorMessages.AVATAR_URL_TOO_LONG_PREFIX
                    + userConfig.getMaxAvatarUrlLength()
                    + ErrorMessages.CHAR_UNIT);
        }
        if (!trimmed.startsWith(UserConstants.HTTPS_SCHEME) && !trimmed.startsWith(UserConstants.HTTP_SCHEME)) {
            throw new BadRequestException(ErrorMessages.AVATAR_URL_SCHEME);
        }
        return trimmed;
    }

    private String normalizeBio(String bio) throws BadRequestException {
        if (StringUtils.isBlank(bio)) {
            return HttpConstants.EMPTY;
        }
        String trimmed = bio.trim();
        if (trimmed.length() > userConfig.getMaxBioLength()) {
            throw new BadRequestException(
                    ErrorMessages.BIO_TOO_LONG_PREFIX + userConfig.getMaxBioLength() + ErrorMessages.CHAR_UNIT);
        }
        return trimmed;
    }

    private static String clipOrDrop(String text, int maxLength) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        String trimmed = text.trim();
        return trimmed.length() > maxLength ? null : trimmed;
    }
}
