package com.flydeer.contract.atlas.request;

import com.flydeer.common.constants.AtlasConstants;
import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AtlasUpdateRequest extends ApiRequest {

    @NotNull(message = ValidationMessages.ATLAS_ID_REQUIRED)
    private Long atlasId;

    @Size(max = AtlasConstants.MAX_NAME_LENGTH, message = ValidationMessages.ATLAS_NAME_TOO_LONG)
    private String name;

    @Size(max = AtlasConstants.MAX_DESCRIPTION_LENGTH, message = ValidationMessages.ATLAS_DESCRIPTION_TOO_LONG)
    private String description;

    private List<@Size(max = AtlasConstants.MAX_TAG_LENGTH, message = ValidationMessages.ATLAS_TAG_TOO_LONG) String>
            tags;
}
