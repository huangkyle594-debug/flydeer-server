package com.flydeer.contract.common.request;

import com.flydeer.common.constants.PageConstants;
import com.flydeer.common.constants.ValidationMessages;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PageRequest<T> extends ApiRequest {

    @NotNull(message = ValidationMessages.QUERY_REQUIRED)
    private T query;

    private String orderBy = PageConstants.DEFAULT_ORDER_BY;

    private Boolean isAsc = true;

    @Max(value = PageConstants.MAX_PAGE, message = ValidationMessages.PAGE_TOO_LARGE)
    private Integer page = PageConstants.DEFAULT_PAGE;

    @Max(value = PageConstants.MAX_PAGE_SIZE, message = ValidationMessages.PAGE_SIZE_TOO_LARGE)
    private Integer pageSize = PageConstants.DEFAULT_PAGE_SIZE;
}
