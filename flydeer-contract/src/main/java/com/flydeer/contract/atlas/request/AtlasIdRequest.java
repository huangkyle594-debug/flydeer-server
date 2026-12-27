package com.flydeer.contract.atlas.request;

import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AtlasIdRequest extends ApiRequest {

    @NotNull(message = ValidationMessages.ATLAS_ID_REQUIRED)
    private Long atlasId;
}
