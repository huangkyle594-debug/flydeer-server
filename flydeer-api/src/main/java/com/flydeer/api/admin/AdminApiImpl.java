package com.flydeer.api.admin;

import com.flydeer.api.atlas.mapping.AtlasListMapping;
import com.flydeer.api.atlas.mapping.AtlasVoMapper;
import com.flydeer.common.exception.business.AtlasForbiddenException;
import com.flydeer.common.exception.business.AtlasNotFoundException;
import com.flydeer.common.exception.business.AtlasNotVisibleException;
import com.flydeer.common.exception.business.UserNotFoundException;
import com.flydeer.common.exception.request.AtlasApproveException;
import com.flydeer.contract.admin.AdminApi;
import com.flydeer.contract.admin.request.DisableUserRequest;
import com.flydeer.contract.atlas.request.AtlasIdRequest;
import com.flydeer.contract.atlas.request.AtlasListRequest;
import com.flydeer.contract.atlas.request.AtlasQuery;
import com.flydeer.contract.atlas.vo.AtlasVO;
import com.flydeer.contract.common.request.PageRequest;
import com.flydeer.contract.common.vo.PageVO;
import com.flydeer.repository.mysql.dto.AtlasDTO;
import com.flydeer.service.atlas.AtlasService;
import com.flydeer.service.user.UserService;
import com.github.pagehelper.PageInfo;
import jakarta.validation.Valid;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AdminApiImpl implements AdminApi {

    private final UserService userService;
    private final AtlasService atlasService;

    @Override
    public void disableUser(@Valid DisableUserRequest request) throws UserNotFoundException {
        userService.disableUser(request.getUserIdToDisable());
    }

    @Override
    public PageVO<AtlasVO> pagePendingAtlases(@Valid AtlasListRequest request) {
        PageRequest<AtlasQuery> pageRequest = AtlasListMapping.toPageRequest(request);
        PageInfo<AtlasDTO> pageInfo = atlasService.pagePending(pageRequest);
        List<AtlasVO> items = pageInfo.getList().stream()
                .map(dto -> AtlasVoMapper.toVO(dto, request.getAllUserIds()))
                .toList();
        return new PageVO<>(items, pageInfo.isHasNextPage(), pageInfo.getTotal());
    }

    @Override
    public void approveAtlas(@Valid AtlasIdRequest request)
            throws AtlasNotFoundException, AtlasApproveException, AtlasNotVisibleException, AtlasForbiddenException {
        atlasService.approvePublish(request.getAtlasId());
    }
}
