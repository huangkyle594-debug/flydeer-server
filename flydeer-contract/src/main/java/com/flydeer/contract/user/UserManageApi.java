package com.flydeer.contract.user;

import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.auth.SmsVerifyException;
import com.flydeer.common.exception.auth.TokenIssueException;
import com.flydeer.common.exception.business.*;
import com.flydeer.contract.common.request.ApiRequest;
import com.flydeer.contract.user.request.BindPhoneRequest;
import com.flydeer.contract.user.request.UpdateUserNameRequest;
import com.flydeer.contract.user.vo.JwtTokenVO;
import com.flydeer.contract.user.vo.UserProfileVO;

public interface UserManageApi {

    UserProfileVO me(ApiRequest request) throws UserNotFoundException, UserInvalidException, NeedVerifyException;

    /**
     * Update display name and re-issue tokens with the new name claim.
     */
    JwtTokenVO updateName(UpdateUserNameRequest request)
            throws UserNotFoundException, UserInvalidException, NeedVerifyException, TokenIssueException;

    JwtTokenVO bindPhone(BindPhoneRequest request)
            throws UserNotFoundException, SmsVerifyException, UserInvalidException, BindPhoneExceedException,
                    PhoneChannelOperateException, NeedVerifyException, TokenIssueException, PhoneAlreadyBindException;

    /**
     * Self-cancel: delete account + {@code UserDeletedEvent}.
     */
    void cancel(ApiRequest request) throws UserNotFoundException;
}
