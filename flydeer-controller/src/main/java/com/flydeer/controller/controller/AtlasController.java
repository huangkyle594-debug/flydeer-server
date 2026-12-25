package com.flydeer.controller.controller;

import com.flydeer.common.exception.auth.NeedLoginException;
import com.flydeer.common.exception.business.*;
import com.flydeer.common.exception.request.AtlasNotPublishedException;
import com.flydeer.common.exception.request.AtlasPublishException;
import com.flydeer.contract.atlas.AtlasApi;
import com.flydeer.contract.atlas.request.AtlasCreateRequest;
import com.flydeer.contract.atlas.request.AtlasIdRequest;
import com.flydeer.contract.atlas.request.AtlasQuery;
import com.flydeer.contract.atlas.request.AtlasUpdateRequest;
import com.flydeer.contract.atlas.vo.AtlasVO;
import com.flydeer.contract.common.request.PageRequest;
import com.flydeer.contract.common.response.ApiResult;
import com.flydeer.contract.common.vo.PageVO;
import com.flydeer.controller.aop.AuthCheck;
import com.flydeer.controller.enums.AuthRequiredLevel;
import com.flydeer.controller.enums.AuthResolveLevel;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/struct-mind/atlases")
public class AtlasController {

    private final AtlasApi atlasApi;

    @PostMapping("/query")
    public ApiResult<PageVO<AtlasVO>> list(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE) @RequestBody(required = false)
                    PageRequest<AtlasQuery> request)
            throws NeedLoginException {

        return ApiResult.ok(atlasApi.pageQuery(request));
    }

    @PostMapping("/detail")
    public ApiResult<AtlasVO> detail(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE) @RequestBody AtlasIdRequest request)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException,
                    AtlasNotPublishedException {

        return ApiResult.ok(atlasApi.getAtlas(request));
    }

    @GetMapping("/tags")
    public ApiResult<List<String>> tags() {
        return ApiResult.ok(atlasApi.listTags());
    }

    @PostMapping("/create")
    public ApiResult<AtlasVO> create(
            @AuthCheck(resolve = AuthResolveLevel.SELF, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    AtlasCreateRequest request)
            throws UserNotFoundException, UserInvalidException {

        return ApiResult.ok(atlasApi.createAtlas(request));
    }

    @PostMapping("/update")
    public ApiResult<AtlasVO> update(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    AtlasUpdateRequest request)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException {

        return ApiResult.ok(atlasApi.updateAtlas(request));
    }

    @PostMapping("/submit-review")
    public ApiResult<Void> submitReview(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    AtlasIdRequest request)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException, AtlasPublishException {

        atlasApi.submitReview(request);
        return ApiResult.ok();
    }

    @PostMapping("/delete")
    public ApiResult<Void> delete(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    AtlasIdRequest request)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException {

        atlasApi.deleteAtlas(request);
        return ApiResult.ok();
    }
}
