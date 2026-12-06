package com.flydeer.service.user;

import com.flydeer.common.exception.business.DelegateNotFoundException;
import com.flydeer.common.exception.request.DelegateSelfException;
import com.flydeer.contract.user.enums.DelegateRelationEnum;
import com.flydeer.contract.user.enums.DelegateStatusEnum;
import com.flydeer.repository.mysql.dto.UserDelegateDTO;
import com.flydeer.repository.mysql.repository.UserDelegateRepository;
import com.flydeer.service.events.user.UserDeletedEvent;
import com.flydeer.service.events.user.UserDisabledEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class UserDelegateService {

    private final UserDelegateRepository userDelegateRepository;

    public List<UserDelegateDTO> queryDelegations(
        Long userId, List<String> status, DelegateRelationEnum relation) {
        if (DelegateRelationEnum.DELEGATED.equals(relation)) {
            return userDelegateRepository.selectDelegatees(userId, status);
        } else {
            return userDelegateRepository.selectDelegators(userId, status);
        }
    }

    public void delegate(Long delegatorId, Long delegatedId) throws DelegateSelfException {
        if (delegatorId.equals(delegatedId)) {
            throw new DelegateSelfException();
        }

        UserDelegateDTO exist = userDelegateRepository.selectDelegation(delegatorId, delegatedId, null);
        if (exist != null) {
            if (DelegateStatusEnum.PENDING.name().equals(exist.getStatus())
                || DelegateStatusEnum.ACCEPTED.name().equals(exist.getStatus())) {
                return;
            }
            userDelegateRepository.updateDelegation(exist.getId(), DelegateStatusEnum.PENDING);
            return;
        }
        userDelegateRepository.insertDelegation(delegatorId, delegatedId);
    }

    public void accept(Long delegatorId, Long delegatedId) throws DelegateNotFoundException {
        UserDelegateDTO exist = userDelegateRepository.selectDelegation(delegatorId, delegatedId, null);
        if (exist == null || !DelegateStatusEnum.PENDING.name().equals(exist.getStatus())) {
            throw new DelegateNotFoundException();
        }
        userDelegateRepository.updateDelegation(exist.getId(), DelegateStatusEnum.ACCEPTED);
    }

    public void revoke(Long delegatorId, Long delegatedId) throws DelegateNotFoundException {
        UserDelegateDTO exist = userDelegateRepository.selectDelegation(delegatorId, delegatedId, null);
        if (exist == null || DelegateStatusEnum.REVOKE.name().equals(exist.getStatus())) {
            throw new DelegateNotFoundException();
        }
        userDelegateRepository.updateDelegation(exist.getId(), DelegateStatusEnum.REVOKE);
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUserDisabled(UserDisabledEvent event) {
        try {
            List<String> status = List.of(DelegateStatusEnum.PENDING.name(), DelegateStatusEnum.ACCEPTED.name());
            userDelegateRepository.updateByCondition(DelegateStatusEnum.REVOKE, event.userId(), null, status);
            userDelegateRepository.updateByCondition(DelegateStatusEnum.REVOKE, null, event.userId(), status);
            log.info("revoked delegate relations for disabled userId={}", event.userId());
        } catch (Exception e) {
            log.error("failed to revoke delegates for disabled userId={}", event.userId(), e);
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUserDeleted(UserDeletedEvent event) {
        try {
            userDelegateRepository.deleteAllInvolving(event.userId());
            log.info("deleted delegate relations for deleted userId={}", event.userId());
        } catch (Exception e) {
            log.error("failed to delete delegates for deleted userId={}", event.userId(), e);
        }
    }
}
