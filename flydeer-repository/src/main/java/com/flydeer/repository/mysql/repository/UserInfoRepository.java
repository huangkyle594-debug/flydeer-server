package com.flydeer.repository.mysql.repository;

import com.flydeer.common.config.PhoneConfig;
import com.flydeer.common.utils.PhoneNumberUtils;
import com.flydeer.contract.user.enums.LoginChannelEnum;
import com.flydeer.contract.user.enums.UserStatusEnum;
import com.flydeer.contract.user.enums.UserVerifiedStatusEnum;
import com.flydeer.repository.mysql.dto.UserInfoDTO;
import com.flydeer.repository.mysql.entity.UserInfoEntity;
import com.flydeer.repository.mysql.entity.UserInfoEntityExample;
import com.flydeer.repository.mysql.mapper.UserInfoMapper;
import com.flydeer.repository.mysql.mapping.UserInfoMapping;
import com.flydeer.repository.mysql.utils.IdGenerateUtils;
import java.util.Collection;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@AllArgsConstructor
public class UserInfoRepository {

    private final UserInfoMapper userInfoMapper;

    private final IdGenerateUtils idGenerateUtils;

    private final PhoneConfig phoneConfig;

    public UserInfoDTO selectById(Long userId) {
        UserInfoEntityExample example = new UserInfoEntityExample();
        example.createCriteria().andIdEqualTo(userId);
        List<UserInfoEntity> rows = userInfoMapper.selectByExample(example);
        if (rows.isEmpty()) {
            return null;
        }
        return UserInfoMapping.INSTANCE.toDto(rows.getFirst());
    }

    public List<UserInfoDTO> selectByIds(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }
        UserInfoEntityExample example = new UserInfoEntityExample();
        example.createCriteria().andIdIn(List.copyOf(userIds));
        return userInfoMapper.selectByExample(example).stream()
                .map(UserInfoMapping.INSTANCE::toDto)
                .toList();
    }

    public UserInfoDTO selectByChannelAndUid(LoginChannelEnum channel, String channelUid) {
        UserInfoEntityExample example = new UserInfoEntityExample();
        example.createCriteria().andChannelEqualTo(channel.name()).andChannelUidEqualTo(channelUid);
        List<UserInfoEntity> rows = userInfoMapper.selectByExample(example);
        if (rows.isEmpty()) {
            return null;
        }
        return UserInfoMapping.INSTANCE.toDto(rows.getFirst());
    }

    public List<UserInfoDTO> selectByPhoneHash(String phoneHash) {
        UserInfoEntityExample example = new UserInfoEntityExample();
        example.createCriteria().andPhoneHashEqualTo(phoneHash);
        return userInfoMapper.selectByExample(example).stream()
                .map(UserInfoMapping.INSTANCE::toDto)
                .toList();
    }

    public UserInfoDTO insertByPhone(String phone) {
        String hashedPhone = PhoneNumberUtils.hashPhone(phone, phoneConfig.getPhoneHashSalt());
        String maskedPhone = PhoneNumberUtils.maskPhone(phone);

        UserInfoEntity user = new UserInfoEntity();
        user.setId(idGenerateUtils.nextUserId());
        user.setChannel(LoginChannelEnum.PHONE.name());
        user.setChannelUid(hashedPhone);
        user.setStatus(UserStatusEnum.STATUS_ACTIVE.getCode());
        user.setPhone(maskedPhone);
        user.setPhoneHash(hashedPhone);
        user.setVerified(UserVerifiedStatusEnum.VERIFIED.getCode());
        user.setName(maskedPhone);
        userInfoMapper.insertSelective(user);
        return UserInfoMapping.INSTANCE.toDto(user);
    }

    public UserInfoDTO insertByOauth(
            LoginChannelEnum channel, String channelUid, String name, String avatarUrl, String bio) {
        UserInfoEntity user = new UserInfoEntity();
        user.setId(idGenerateUtils.nextUserId());
        user.setChannel(channel.name());
        user.setChannelUid(channelUid);
        user.setStatus(UserStatusEnum.STATUS_ACTIVE.getCode());
        user.setVerified(UserVerifiedStatusEnum.UN_VERIFIED.getCode());
        user.setName(name);
        user.setAvatarUrl(avatarUrl);
        user.setBio(bio);
        userInfoMapper.insertSelective(user);
        return UserInfoMapping.INSTANCE.toDto(user);
    }

    public void update(UserInfoDTO dto) {
        UserInfoEntity entity = UserInfoMapping.INSTANCE.dto2entity(dto);
        userInfoMapper.updateByPrimaryKeySelective(entity);
    }

    public void deleteById(Long userId) {
        userInfoMapper.deleteByPrimaryKey(userId);
    }
}
