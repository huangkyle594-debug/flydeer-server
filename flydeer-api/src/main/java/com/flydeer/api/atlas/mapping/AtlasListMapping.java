package com.flydeer.api.atlas.mapping;

import com.flydeer.contract.atlas.request.AtlasListRequest;
import com.flydeer.contract.atlas.request.AtlasQuery;
import com.flydeer.contract.common.request.PageRequest;

public final class AtlasListMapping {

    private AtlasListMapping() {}

    public static PageRequest<AtlasQuery> toPageRequest(AtlasListRequest request) {
        PageRequest<AtlasQuery> page = new PageRequest<>();
        page.setUserId(request.getUserId());
        page.setVerified(request.isVerified());
        page.setDisplayName(request.getDisplayName());
        page.setAllUserIds(request.getAllUserIds());
        AtlasQuery query = new AtlasQuery();
        query.setKeyword(request.getKeyword());
        query.setScope(request.getScope());
        query.setTags(request.getTags());
        query.setStatus(request.getStatus());
        page.setQuery(query);
        page.setOrderBy(request.getOrderBy());
        page.setIsAsc(request.getIsAsc());
        page.setPage(request.getPage());
        page.setPageSize(request.getPageSize());
        return page;
    }
}
