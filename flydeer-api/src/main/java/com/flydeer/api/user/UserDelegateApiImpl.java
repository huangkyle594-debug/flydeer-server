package com.flydeer.api.user;

import com.flydeer.api.user.mapping.UserDelegateMapping;
import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.business.DelegateNotFoundException;
import com.flydeer.common.exception.business.UserInvalidException;
import com.flydeer.common.exception.business.UserNotFoundException;
import com.flydeer.common.exception.request.DelegateSelfException;
import com.flydeer.contract.user.UserDelegateApi;
import com.flydeer.contract.user.request.CreateDelegationRequest;
import com.flydeer.contract.user.request.DelegationIdRequest;
import com.flydeer.contract.user.request.ListDelegationRequest;
import com.flydeer.contract.user.vo.DelegateVO;
import com.flydeer.repository.mysql.dto.UserDelegateDTO;
import com.flydeer.repository.mysql.dto.UserInfoDTO;
import com.flydeer.service.options.user.UserOptions;
import com.flydeer.service.user.UserDelegateService;
import com.flydeer.service.user.UserService;
import jakarta.validation.Valid;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserDelegateApiImpl implements UserDelegateApi {

    private final UserDelegateService userDelegateService;

    private final UserService userService;

    @Override
    public List<DelegateVO> list(@Valid ListDelegationRequest request) {
        List<UserDelegateDTO> list = userDelegateService.queryDelegations(
                request.getUserId(), request.statusNullIfEmpty(), request.getRelation());
        return UserDelegateMapping.INSTANCE.toVOList(list, namesOf(list));
    }

    @Override
    public DelegateVO create(@Valid CreateDelegationRequest request)
            throws UserNotFoundException, UserInvalidException, DelegateSelfException, NeedVerifyException {
        userService.queryUser(
                request.getDelegatedUserId(),
                UserOptions.option().requireActive().requireVerify());
        return toVO(userDelegateService.delegate(request.getUserId(), request.getDelegatedUserId()));
    }

    @Override
    public DelegateVO accept(@Valid DelegationIdRequest request)
            throws UserNotFoundException, UserInvalidException, DelegateNotFoundException, NeedVerifyException {
        UserDelegateDTO current = userDelegateService.getById(request.getDelegationId());
        userService.queryUser(
                current.getDelegatorId(), UserOptions.option().requireActive().requireVerify());
        return toVO(userDelegateService.accept(request.getDelegationId(), request.getUserId()));
    }

    @Override
    public DelegateVO revoke(@Valid DelegationIdRequest request) throws DelegateNotFoundException {
        return toVO(userDelegateService.revoke(request.getDelegationId(), request.getUserId()));
    }

    private DelegateVO toVO(UserDelegateDTO dto) {
        return UserDelegateMapping.INSTANCE.toVO(dto, namesOf(List.of(dto)));
    }

    private Map<Long, String> namesOf(List<UserDelegateDTO> list) {
        Set<Long> userIds = new HashSet<>();
        for (UserDelegateDTO dto : list) {
            userIds.add(dto.getDelegatorId());
            userIds.add(dto.getDelegatedId());
        }
        return userService.queryUsers(userIds).stream()
                .collect(Collectors.toMap(
                        UserInfoDTO::getId,
                        user -> user.getName() == null ? "" : user.getName(),
                        (left, right) -> left));
    }
}
