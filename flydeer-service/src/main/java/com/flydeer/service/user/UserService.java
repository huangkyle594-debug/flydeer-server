package com.flydeer.service.user;

import com.flydeer.common.config.PhoneConfig;
import com.flydeer.common.constants.UserConstants;
import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.business.*;
import com.flydeer.common.utils.PhoneNumberUtils;
import com.flydeer.common.utils.TextUtils;
import com.flydeer.contract.user.enums.DelegateStatusEnum;
import com.flydeer.contract.user.enums.LoginChannelEnum;
import com.flydeer.contract.user.enums.UserStatusEnum;
import com.flydeer.contract.user.enums.UserVerifiedStatusEnum;
import com.flydeer.repository.mysql.dto.UserDelegateDTO;
import com.flydeer.repository.mysql.dto.UserInfoDTO;
import com.flydeer.repository.mysql.repository.UserDelegateRepository;
import com.flydeer.repository.mysql.repository.UserInfoRepository;
import com.flydeer.service.events.user.UserDeletedEvent;
import com.flydeer.service.events.user.UserDisabledEvent;
import com.flydeer.service.events.user.UserNameUpdatedEvent;
import com.flydeer.service.oauth.model.OauthUserRecord;
import com.flydeer.service.options.user.UserOptions;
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

    private final UserDelegateRepository userDelegateRepository;

    private final PhoneConfig phoneConfig;

    private final ApplicationEventPublisher eventPublisher;

    public UserInfoDTO queryUser(Long userId) throws UserNotFoundException, UserInvalidException, NeedVerifyException {
        return queryUser(userId, UserOptions.option());
    }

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
        if (options.hasWithDelegatorIds() || options.hasWithApprovalDelegatorIds()) {
            List<String> status =
                    options.hasWithApprovalDelegatorIds() ? List.of(DelegateStatusEnum.ACCEPTED.name()) : null;
            List<Long> delegatedIds = userDelegateRepository.selectDelegators(userId, status).stream()
                    .map(UserDelegateDTO::getDelegatedId)
                    .toList();
            user.setDelegatorIds(delegatedIds);
        }
        return user;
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
        UserInfoDTO exist = userInfoRepository.selectByChannelAndUid(channel, info.channelUid());
        if (exist != null) {
            ensureActive(exist);
            return exist;
        }
        try {
            return userInfoRepository.insertByOauth(channel, info.channelUid(), info.username());
        } catch (DataIntegrityViolationException ex) {
            return requireExisting(channel, info.channelUid());
        }
    }

    private UserInfoDTO requireExisting(LoginChannelEnum channel, String channelUid) throws UserInvalidException {
        UserInfoDTO exist = userInfoRepository.selectByChannelAndUid(channel, channelUid);
        if (exist == null) {
            throw new IllegalStateException("user missing after unique constraint conflict");
        }
        ensureActive(exist);
        return exist;
    }

    /**
     * Update display name and publish {@link UserNameUpdatedEvent}.
     * Side effects (e.g. denormalized name sync) are handled by async listeners.
     */
    @Transactional
    public UserInfoDTO updateUserName(Long userId, String userName)
            throws UserNotFoundException, UserInvalidException, NeedVerifyException {
        UserInfoDTO user =
                queryUser(userId, UserOptions.option().requireActive().requireVerify());
        String oldName = user.getName();
        String name = TextUtils.trimText(userName, UserConstants.MAX_USER_NAME_LENGTH);
        UserInfoDTO dto = new UserInfoDTO();
        dto.setId(userId);
        dto.setName(name);
        userInfoRepository.update(dto);
        user.setName(name);
        eventPublisher.publishEvent(new UserNameUpdatedEvent(userId, oldName, name));
        return user;
    }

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
}
