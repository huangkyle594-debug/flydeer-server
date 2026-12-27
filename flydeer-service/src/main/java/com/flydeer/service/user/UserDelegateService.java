package com.flydeer.service.user;

import com.flydeer.common.exception.business.DelegateNotFoundException;
import com.flydeer.common.exception.request.DelegateSelfException;
import com.flydeer.contract.user.enums.DelegateRelationEnum;
import com.flydeer.contract.user.enums.DelegateStatusEnum;
import com.flydeer.repository.mysql.dto.UserDelegateDTO;
import com.flydeer.repository.mysql.repository.UserDelegateRepository;
import com.flydeer.service.events.user.UserDeletedEvent;
import com.flydeer.service.events.user.UserDisabledEvent;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Service
@AllArgsConstructor
public class UserDelegateService {

    private final UserDelegateRepository userDelegateRepository;

    public List<UserDelegateDTO> queryDelegations(Long userId, List<String> status, DelegateRelationEnum relation) {
        if (DelegateRelationEnum.DELEGATED.equals(relation)) {
            return userDelegateRepository.listByDelegatedId(userId, status);
        }
        return userDelegateRepository.listByDelegatorId(userId, status);
    }

    public List<Long> listAcceptedDelegatedIds(Long userId) {
        return queryDelegations(userId, List.of(DelegateStatusEnum.ACCEPTED.name()), DelegateRelationEnum.DELEGATOR)
                .stream()
                .map(UserDelegateDTO::getDelegatedId)
                .toList();
    }

    public UserDelegateDTO getById(Long delegationId) throws DelegateNotFoundException {
        UserDelegateDTO exist = userDelegateRepository.selectById(delegationId);
        if (exist == null) {
            throw new DelegateNotFoundException();
        }
        return exist;
    }

    public UserDelegateDTO delegate(Long delegatorId, Long delegatedId) throws DelegateSelfException {
        if (delegatorId.equals(delegatedId)) {
            throw new DelegateSelfException();
        }

        UserDelegateDTO exist = userDelegateRepository.selectDelegation(delegatorId, delegatedId, null);
        if (exist != null) {
            if (DelegateStatusEnum.PENDING.name().equals(exist.getStatus())
                    || DelegateStatusEnum.ACCEPTED.name().equals(exist.getStatus())) {
                return exist;
            }
            userDelegateRepository.updateDelegation(exist.getId(), DelegateStatusEnum.PENDING);
            exist.setStatus(DelegateStatusEnum.PENDING.name());
            return exist;
        }
        return userDelegateRepository.insertDelegation(delegatorId, delegatedId);
    }

    public UserDelegateDTO accept(Long delegationId, Long currentUserId) throws DelegateNotFoundException {
        UserDelegateDTO exist = getById(delegationId);
        if (!currentUserId.equals(exist.getDelegatedId())
                || !DelegateStatusEnum.PENDING.name().equals(exist.getStatus())) {
            throw new DelegateNotFoundException();
        }
        userDelegateRepository.updateDelegation(exist.getId(), DelegateStatusEnum.ACCEPTED);
        exist.setStatus(DelegateStatusEnum.ACCEPTED.name());
        return exist;
    }

    public UserDelegateDTO revoke(Long delegationId, Long currentUserId) throws DelegateNotFoundException {
        UserDelegateDTO exist = getById(delegationId);
        boolean involved = currentUserId.equals(exist.getDelegatorId()) || currentUserId.equals(exist.getDelegatedId());
        if (!involved || DelegateStatusEnum.REVOKE.name().equals(exist.getStatus())) {
            throw new DelegateNotFoundException();
        }
        userDelegateRepository.updateDelegation(exist.getId(), DelegateStatusEnum.REVOKE);
        exist.setStatus(DelegateStatusEnum.REVOKE.name());
        return exist;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUserDisabled(UserDisabledEvent event) {
        try {
            List<String> status = List.of(DelegateStatusEnum.PENDING.name(), DelegateStatusEnum.ACCEPTED.name());
            userDelegateRepository.updateByCondition(DelegateStatusEnum.REVOKE, event.getUserId(), null, status);
            userDelegateRepository.updateByCondition(DelegateStatusEnum.REVOKE, null, event.getUserId(), status);
            log.info("revoked delegate relations for disabled userId={}", event.getUserId());
        } catch (Exception e) {
            log.error("failed to revoke delegates for disabled userId={}", event.getUserId(), e);
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUserDeleted(UserDeletedEvent event) {
        try {
            userDelegateRepository.deleteAllInvolving(event.getUserId());
            log.info("deleted delegate relations for deleted userId={}", event.getUserId());
        } catch (Exception e) {
            log.error("failed to delete delegates for deleted userId={}", event.getUserId(), e);
        }
    }
}
