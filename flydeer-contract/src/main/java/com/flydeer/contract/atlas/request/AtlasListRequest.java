package com.flydeer.contract.atlas.request;

import com.flydeer.common.constants.PageConstants;
import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.atlas.enums.AtlasPermissionScopeEnum;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.Max;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AtlasListRequest extends ApiRequest {

    private String keyword;

    private AtlasPermissionScopeEnum scope;

    private List<String> tags;

    private String status;

    private String orderBy = PageConstants.DEFAULT_ORDER_BY;

    private Boolean isAsc = true;

    @Max(value = PageConstants.MAX_PAGE, message = ValidationMessages.PAGE_TOO_LARGE)
    private Integer page = PageConstants.DEFAULT_PAGE;

    @Max(value = PageConstants.MAX_PAGE_SIZE, message = ValidationMessages.PAGE_SIZE_TOO_LARGE)
    private Integer pageSize = PageConstants.DEFAULT_PAGE_SIZE;
}
