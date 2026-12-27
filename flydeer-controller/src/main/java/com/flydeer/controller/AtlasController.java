package com.flydeer.controller;

import com.flydeer.common.constants.ApiPaths;
import com.flydeer.common.exception.auth.NeedLoginException;
import com.flydeer.common.exception.business.*;
import com.flydeer.common.exception.request.AtlasNotPublishedException;
import com.flydeer.common.exception.request.AtlasPublishException;
import com.flydeer.contract.atlas.AtlasApi;
import com.flydeer.contract.atlas.request.AtlasCreateRequest;
import com.flydeer.contract.atlas.request.AtlasIdRequest;
import com.flydeer.contract.atlas.request.AtlasListRequest;
import com.flydeer.contract.atlas.request.AtlasUpdateRequest;
import com.flydeer.contract.atlas.vo.AtlasVO;
import com.flydeer.contract.common.response.ApiResult;
import com.flydeer.contract.common.vo.PageVO;
import com.flydeer.controller.web.AuthCheck;
import com.flydeer.controller.web.AuthRequiredLevel;
import com.flydeer.controller.web.AuthResolveLevel;
import jakarta.validation.Valid;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping(ApiPaths.ATLASES)
public class AtlasController {

    private final AtlasApi atlasApi;

    @GetMapping
    public ApiResult<PageVO<AtlasVO>> list(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE) @Valid AtlasListRequest request) throws NeedLoginException {
        return ApiResult.ok(atlasApi.pageQuery(request));
    }

    @GetMapping(ApiPaths.ATLASES_TAGS)
    public ApiResult<List<String>> tags() {
        return ApiResult.ok(atlasApi.listTags());
    }

    @GetMapping(ApiPaths.ATLASES_ID)
    public ApiResult<AtlasVO> detail(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE) AtlasIdRequest request,
            @PathVariable(ApiPaths.VAR_ATLAS_ID) Long atlasId)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException,
                    AtlasNotPublishedException {
        request.setAtlasId(atlasId);
        return ApiResult.ok(atlasApi.getAtlas(request));
    }

    @PostMapping
    public ApiResult<AtlasVO> create(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.VERIFIED) @Valid @RequestBody
                    AtlasCreateRequest request)
            throws UserNotFoundException, UserInvalidException {
        return ApiResult.ok(atlasApi.createAtlas(request));
    }

    @PatchMapping(ApiPaths.ATLASES_ID)
    public ApiResult<AtlasVO> update(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    AtlasUpdateRequest request,
            @PathVariable(ApiPaths.VAR_ATLAS_ID) Long atlasId)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException {
        request.setAtlasId(atlasId);
        return ApiResult.ok(atlasApi.updateAtlas(request));
    }

    @PostMapping(ApiPaths.ATLASES_REVIEW_SUBMISSIONS)
    public ApiResult<Void> submitReview(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED)
                    AtlasIdRequest request,
            @PathVariable(ApiPaths.VAR_ATLAS_ID) Long atlasId)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException, AtlasPublishException {
        request.setAtlasId(atlasId);
        atlasApi.submitReview(request);
        return ApiResult.ok();
    }

    @DeleteMapping(ApiPaths.ATLASES_ID)
    public ApiResult<Void> delete(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED)
                    AtlasIdRequest request,
            @PathVariable(ApiPaths.VAR_ATLAS_ID) Long atlasId)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException {
        request.setAtlasId(atlasId);
        atlasApi.deleteAtlas(request);
        return ApiResult.ok();
    }
}
