package com.flydeer.controller;

import com.flydeer.common.constants.ApiPaths;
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
import com.flydeer.controller.web.AuthCheck;
import com.flydeer.controller.web.AuthRequiredLevel;
import com.flydeer.controller.web.AuthResolveLevel;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping(ApiPaths.STRUCT_MIND)
public class GraphController {

    private final GraphApi graphApi;

    @GetMapping(ApiPaths.GRAPHS_BY_ATLAS)
    public ApiResult<List<GraphMetaVO>> list(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE) GraphListRequest request,
            @PathVariable(ApiPaths.VAR_ATLAS_ID) Long atlasId)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException,
                    AtlasNotPublishedException {
        request.setAtlasId(atlasId);
        return ApiResult.ok(graphApi.list(request));
    }

    @GetMapping(ApiPaths.GRAPHS_CONTENT_BY_ATLAS)
    public ApiResult<List<GraphVO>> listContent(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE) GraphListRequest request,
            @PathVariable(ApiPaths.VAR_ATLAS_ID) Long atlasId)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException,
                    AtlasNotPublishedException, GraphContentTooLargeException {
        request.setAtlasId(atlasId);
        return ApiResult.ok(graphApi.listContent(request));
    }

    @GetMapping(ApiPaths.GRAPHS_ID)
    public ApiResult<GraphVO> detail(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE) GraphIdRequest request,
            @PathVariable(ApiPaths.VAR_GRAPH_ID) String graphId)
            throws GraphNotFoundException, AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException,
                    AtlasNotPublishedException {
        request.setGraphId(graphId);
        return ApiResult.ok(graphApi.detail(request));
    }

    @PutMapping(ApiPaths.GRAPHS_ID)
    public ApiResult<GraphMetaVO> save(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    GraphSaveRequest request,
            @PathVariable(ApiPaths.VAR_GRAPH_ID) String graphId)
            throws GraphIdInvalidException, GraphIdExistsException, GraphContentTooLargeException,
                    GraphParentInvalidException, GraphRevConflictException, AtlasNotFoundException,
                    AtlasForbiddenException, AtlasNotVisibleException, BadRequestException {
        request.setGraphId(graphId);
        return ApiResult.ok(graphApi.save(request));
    }

    @PutMapping(ApiPaths.GRAPHS_BY_ATLAS)
    public ApiResult<GraphBatchSaveVO> batchSave(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    GraphBatchSaveRequest request,
            @PathVariable(ApiPaths.VAR_ATLAS_ID) Long atlasId)
            throws AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException, BadRequestException,
                    GraphContentTooLargeException {
        request.setAtlasId(atlasId);
        return ApiResult.ok(graphApi.batchSave(request));
    }

    @PatchMapping(ApiPaths.GRAPHS_ID)
    public ApiResult<GraphMetaVO> rename(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    GraphRenameRequest request,
            @PathVariable(ApiPaths.VAR_GRAPH_ID) String graphId)
            throws GraphNotFoundException, AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException {
        request.setGraphId(graphId);
        return ApiResult.ok(graphApi.rename(request));
    }

    @PutMapping(ApiPaths.GRAPHS_PARENT)
    public ApiResult<GraphMetaVO> move(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED) @RequestBody
                    GraphMoveRequest request,
            @PathVariable(ApiPaths.VAR_GRAPH_ID) String graphId)
            throws GraphNotFoundException, GraphParentInvalidException, AtlasNotFoundException, AtlasForbiddenException,
                    AtlasNotVisibleException {
        request.setGraphId(graphId);
        return ApiResult.ok(graphApi.move(request));
    }

    @DeleteMapping(ApiPaths.GRAPHS_ID)
    public ApiResult<GraphDeleteVO> delete(
            @AuthCheck(resolve = AuthResolveLevel.DELEGATE, required = AuthRequiredLevel.VERIFIED)
                    GraphIdRequest request,
            @PathVariable(ApiPaths.VAR_GRAPH_ID) String graphId)
            throws GraphNotFoundException, AtlasNotFoundException, AtlasForbiddenException, AtlasNotVisibleException {
        request.setGraphId(graphId);
        return ApiResult.ok(graphApi.delete(request));
    }
}
