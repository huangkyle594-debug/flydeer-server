package com.flydeer.controller;

import com.flydeer.common.constants.ApiPaths;
import com.flydeer.common.exception.business.AtlasForbiddenException;
import com.flydeer.common.exception.business.AtlasNotFoundException;
import com.flydeer.common.exception.business.AtlasNotVisibleException;
import com.flydeer.common.exception.business.UserNotFoundException;
import com.flydeer.common.exception.request.AtlasApproveException;
import com.flydeer.contract.admin.AdminApi;
import com.flydeer.contract.admin.request.DisableUserRequest;
import com.flydeer.contract.atlas.request.AtlasIdRequest;
import com.flydeer.contract.atlas.request.AtlasListRequest;
import com.flydeer.contract.atlas.vo.AtlasVO;
import com.flydeer.contract.common.response.ApiResult;
import com.flydeer.contract.common.vo.PageVO;
import com.flydeer.controller.web.AuthCheck;
import com.flydeer.controller.web.AuthRequiredLevel;
import com.flydeer.controller.web.AuthResolveLevel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping(ApiPaths.ADMIN)
public class AdminController {

    private final AdminApi adminApi;

    @PostMapping(ApiPaths.ADMIN_DISABLE_USER)
    public ApiResult<Void> disableUser(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.ADMIN) DisableUserRequest request,
            @PathVariable(ApiPaths.VAR_USER_ID) Long userId)
            throws UserNotFoundException {
        request.setUserIdToDisable(userId);
        adminApi.disableUser(request);
        return ApiResult.ok();
    }

    @GetMapping(ApiPaths.ADMIN_ATLASES)
    public ApiResult<PageVO<AtlasVO>> pagePendingAtlases(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.ADMIN) @Valid
                    AtlasListRequest request) {
        return ApiResult.ok(adminApi.pagePendingAtlases(request));
    }

    @PostMapping(ApiPaths.ADMIN_ATLAS_APPROVAL)
    public ApiResult<Void> approveAtlas(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.ADMIN) AtlasIdRequest request,
            @PathVariable(ApiPaths.VAR_ATLAS_ID) Long atlasId)
            throws AtlasNotFoundException, AtlasApproveException, AtlasNotVisibleException, AtlasForbiddenException {
        request.setAtlasId(atlasId);
        adminApi.approveAtlas(request);
        return ApiResult.ok();
    }
}
