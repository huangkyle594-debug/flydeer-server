package com.flydeer.contract.graph.request;

import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class GraphListRequest extends ApiRequest {

    @NotNull(message = ValidationMessages.ATLAS_ID_REQUIRED)
    private Long atlasId;

    private String keyword;
}
