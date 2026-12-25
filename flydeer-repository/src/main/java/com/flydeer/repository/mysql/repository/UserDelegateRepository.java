package com.flydeer.repository.mysql.repository;

import com.flydeer.contract.user.enums.DelegateStatusEnum;
import com.flydeer.repository.mysql.dto.UserDelegateDTO;
import com.flydeer.repository.mysql.entity.UserDelegateEntity;
import com.flydeer.repository.mysql.entity.UserDelegateEntityExample;
import com.flydeer.repository.mysql.mapper.UserDelegateMapper;
import com.flydeer.repository.mysql.mapping.UserDelegateMapping;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

@Repository
@AllArgsConstructor
public class UserDelegateRepository {

    private final UserDelegateMapper userDelegateMapper;

    public List<UserDelegateDTO> selectDelegators(Long userId) {
        return selectDelegators(userId, null);
    }

    public List<UserDelegateDTO> selectDelegators(Long userId, List<String> status) {
        UserDelegateEntityExample example = new UserDelegateEntityExample();
        UserDelegateEntityExample.Criteria criteria = example.createCriteria();
        criteria.andDelegatorIdEqualTo(userId);
        if (status != null) {
            criteria.andStatusIn(status);
        }
        return userDelegateMapper.selectByExample(example).stream()
                .map(UserDelegateMapping.INSTANCE::toDto)
                .toList();
    }

    public List<UserDelegateDTO> selectDelegatees(Long userId) {
        return selectDelegatees(userId, null);
    }

    public List<UserDelegateDTO> selectDelegatees(Long userId, List<String> status) {
        UserDelegateEntityExample example = new UserDelegateEntityExample();
        UserDelegateEntityExample.Criteria criteria = example.createCriteria();
        criteria.andDelegatedIdEqualTo(userId);
        if (status != null) {
            criteria.andStatusIn(status);
        }
        return userDelegateMapper.selectByExample(example).stream()
                .map(UserDelegateMapping.INSTANCE::toDto)
                .toList();
    }

    public UserDelegateDTO selectDelegation(Long delegatorId, Long delegatedId, String status) {
        UserDelegateEntityExample example = new UserDelegateEntityExample();
        UserDelegateEntityExample.Criteria criteria =
                example.createCriteria().andDelegatorIdEqualTo(delegatorId).andDelegatedIdEqualTo(delegatedId);
        if (StringUtils.isNotBlank(status)) {
            criteria.andStatusEqualTo(status);
        }
        List<UserDelegateEntity> rows = userDelegateMapper.selectByExample(example);
        if (rows.isEmpty()) {
            return null;
        }
        return UserDelegateMapping.INSTANCE.toDto(rows.getFirst());
    }

    public void insertDelegation(Long delegatorId, Long delegatedId) {
        UserDelegateDTO insert = new UserDelegateDTO();
        insert.setDelegatorId(delegatorId);
        insert.setDelegatedId(delegatedId);
        insert.setStatus(DelegateStatusEnum.PENDING.name());
        UserDelegateEntity entity = UserDelegateMapping.INSTANCE.dto2entity(insert);
        userDelegateMapper.insertSelective(entity);
    }

    public void updateDelegation(Long id, DelegateStatusEnum status) {
        UserDelegateDTO update = new UserDelegateDTO();
        update.setId(id);
        update.setStatus(status.name());
        UserDelegateEntity entity = UserDelegateMapping.INSTANCE.dto2entity(update);
        userDelegateMapper.updateByPrimaryKeySelective(entity);
    }

    public void updateByCondition(
            DelegateStatusEnum targetStatus, Long delegatorId, Long delegatedId, List<String> status) {
        UserDelegateEntityExample example = new UserDelegateEntityExample();
        UserDelegateEntityExample.Criteria criteria = example.createCriteria();
        if (Objects.nonNull(delegatorId)) {
            criteria.andDelegatorIdEqualTo(delegatorId);
        }
        if (Objects.nonNull(delegatedId)) {
            criteria.andDelegatedIdEqualTo(delegatedId);
        }
        if (!CollectionUtils.isEmpty(status)) {
            criteria.andStatusIn(status);
        }

        UserDelegateEntity target = new UserDelegateEntity();
        target.setStatus(targetStatus.name());
        userDelegateMapper.updateByExampleSelective(target, example);
    }

    /**
     * Physically delete all relations where the user is either side.
     */
    public void deleteAllInvolving(Long userId) {
        UserDelegateEntityExample example = new UserDelegateEntityExample();
        example.createCriteria().andDelegatorIdEqualTo(userId);
        example.or().andDelegatedIdEqualTo(userId);
        userDelegateMapper.deleteByExample(example);
    }
}
