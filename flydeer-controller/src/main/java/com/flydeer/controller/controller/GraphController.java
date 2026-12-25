package com.flydeer.controller.controller;

import com.flydeer.common.exception.business.AtlasForbiddenException;
import com.flydeer.common.exception.business.AtlasNotFoundException;
import com.flydeer.common.exception.business.AtlasNotVisibleException;
import com.flydeer.common.exception.business.GraphNotFoundException;
import com.flydeer.common.exception.request.AtlasNotPublishedException;
import com.flydeer.common.exception.request.BadRequestException;
import com.flydeer.common.exception.request.GraphContentTooLargeException;
import com.flydeer.common.exception.request.GraphIdExistsException;
import com.flydeer.common.exception.request.GraphIdInvalidException;
import com.flydeer.common.exception.request.GraphParentInvalidException;
import com.flydeer.common.exception.request.GraphRevConflictException;
import com.flydeer.contract.common.response.ApiResult;
import com.flydeer.contract.graph.GraphApi;
import com.flydeer.contract.graph.request.GraphBatchSaveRequest;
import com.flydeer.contract.graph.request.GraphIdRequest;
import com.flydeer.contract.graph.request.GraphListRequest;
import com.flydeer.contract.graph.request.GraphMoveRequest;
import com.flydeer.contract.graph.request.GraphRenameRequest;
import com.flydeer.contract.graph.request.GraphSaveRequest;
import com.flydeer.contract.graph.vo.GraphBatchSaveVO;
import com.flydeer.contract.graph.vo.GraphDeleteVO;
import com.flydeer.contract.graph.vo.GraphMetaVO;
import com.flydeer.contract.graph.vo.GraphVO;
import com.flydeer.controller.aop.AuthCheck;
import com.flydeer.controller.enums.AuthRequiredLevel;
import com.flydeer.controller.enums.AuthResolveLevel;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/struct-mind/graphs")
public class GraphController {

    private final GraphApi graphApi;

    @PostMapping("/list")
    public ApiResult<List<GraphMetaVO>> list(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE) @RequestBody GraphListRequest request)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException,
                    AtlasNotPublishedException {

        return ApiResult.ok(graphApi.list(request));
    }

    @PostMapping("/detail")
    public ApiResult<GraphVO> detail(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE) @RequestBody GraphIdRequest request)
            throws GraphNotFoundException, AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException,
                    AtlasNotPublishedException {

        return ApiResult.ok(graphApi.detail(request));
    }

    @PostMapping("/save")
    public ApiResult<GraphMetaVO> save(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    GraphSaveRequest request)
            throws GraphIdInvalidException, GraphIdExistsException, GraphContentTooLargeException,
                    GraphParentInvalidException, GraphRevConflictException, AtlasNotFoundException,
                    AtlasForbiddenException, AtlasNotVisibleException, BadRequestException {

        return ApiResult.ok(graphApi.save(request));
    }

    @PostMapping("/batch-save")
    public ApiResult<GraphBatchSaveVO> batchSave(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    GraphBatchSaveRequest request)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException, BadRequestException,
                    GraphContentTooLargeException {

        return ApiResult.ok(graphApi.batchSave(request));
    }

    @PostMapping("/rename")
    public ApiResult<GraphMetaVO> rename(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    GraphRenameRequest request)
            throws GraphNotFoundException, AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException {

        return ApiResult.ok(graphApi.rename(request));
    }

    @PostMapping("/move")
    public ApiResult<GraphMetaVO> move(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    GraphMoveRequest request)
            throws GraphNotFoundException, GraphParentInvalidException, AtlasNotFoundException, AtlasForbiddenException,
                    AtlasNotVisibleException {

        return ApiResult.ok(graphApi.move(request));
    }

    @PostMapping("/delete")
    public ApiResult<GraphDeleteVO> delete(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    GraphIdRequest request)
            throws GraphNotFoundException, AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException {

        return ApiResult.ok(graphApi.delete(request));
    }

    @PostMapping("/list-content")
    public ApiResult<List<GraphVO>> listContent(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE) @RequestBody GraphListRequest request)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException,
                    AtlasNotPublishedException, GraphContentTooLargeException {

        return ApiResult.ok(graphApi.listContent(request));
    }
}
