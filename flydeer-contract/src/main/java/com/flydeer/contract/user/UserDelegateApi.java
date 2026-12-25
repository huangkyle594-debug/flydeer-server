package com.flydeer.contract.user;

import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.business.DelegateNotFoundException;
import com.flydeer.common.exception.business.UserInvalidException;
import com.flydeer.common.exception.business.UserNotFoundException;
import com.flydeer.common.exception.request.DelegateSelfException;
import com.flydeer.contract.user.request.CreateDelegationRequest;
import com.flydeer.contract.user.request.DelegationIdRequest;
import com.flydeer.contract.user.request.ListDelegationRequest;
import com.flydeer.contract.user.vo.DelegateVO;
import java.util.List;

public interface UserDelegateApi {

    List<DelegateVO> list(ListDelegationRequest request);

    DelegateVO create(CreateDelegationRequest request)
            throws UserNotFoundException, UserInvalidException, DelegateSelfException, NeedVerifyException;

    DelegateVO accept(DelegationIdRequest request)
            throws UserNotFoundException, UserInvalidException, DelegateNotFoundException, NeedVerifyException;

    DelegateVO revoke(DelegationIdRequest request) throws DelegateNotFoundException;
}
