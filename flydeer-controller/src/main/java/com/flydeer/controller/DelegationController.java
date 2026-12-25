package com.flydeer.controller;

import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.business.DelegateNotFoundException;
import com.flydeer.common.exception.business.UserInvalidException;
import com.flydeer.common.exception.business.UserNotFoundException;
import com.flydeer.common.exception.request.DelegateSelfException;
import com.flydeer.contract.common.response.ApiResult;
import com.flydeer.contract.user.UserDelegateApi;
import com.flydeer.contract.user.request.CreateDelegationRequest;
import com.flydeer.contract.user.request.DelegationIdRequest;
import com.flydeer.contract.user.request.ListDelegationRequest;
import com.flydeer.contract.user.vo.DelegateVO;
import com.flydeer.controller.web.AuthCheck;
import com.flydeer.controller.web.AuthRequiredLevel;
import com.flydeer.controller.web.AuthResolveLevel;
import jakarta.validation.Valid;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/delegations")
public class DelegationController {

    private final UserDelegateApi userDelegateApi;

    @GetMapping
    public ApiResult<List<DelegateVO>> list(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.AUTHENTICATED) @Valid
                    ListDelegationRequest request) {
        return ApiResult.ok(userDelegateApi.list(request));
    }

    @PostMapping
    public ApiResult<DelegateVO> create(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.VERIFIED) @Valid @RequestBody
                    CreateDelegationRequest request)
            throws UserNotFoundException, UserInvalidException, DelegateSelfException, NeedVerifyException {
        return ApiResult.ok(userDelegateApi.create(request));
    }

    @PutMapping("/{id}/acceptance")
    public ApiResult<DelegateVO> accept(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.VERIFIED)
                    DelegationIdRequest request,
            @PathVariable("id") Long id)
            throws UserNotFoundException, UserInvalidException, DelegateNotFoundException, NeedVerifyException {
        request.setDelegationId(id);
        return ApiResult.ok(userDelegateApi.accept(request));
    }

    @DeleteMapping("/{id}")
    public ApiResult<DelegateVO> revoke(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.VERIFIED)
                    DelegationIdRequest request,
            @PathVariable("id") Long id)
            throws DelegateNotFoundException {
        request.setDelegationId(id);
        return ApiResult.ok(userDelegateApi.revoke(request));
    }
}
