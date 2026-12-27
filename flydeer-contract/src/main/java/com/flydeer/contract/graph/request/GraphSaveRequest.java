package com.flydeer.contract.graph.request;

import com.fasterxml.jackson.databind.JsonNode;
import com.flydeer.common.constants.GraphConstants;
import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class GraphSaveRequest extends ApiRequest {

    @NotBlank(message = ValidationMessages.GRAPH_ID_REQUIRED)
    private String graphId;

    @NotNull(message = ValidationMessages.ATLAS_ID_REQUIRED)
    private Long atlasId;

    @NotBlank(message = ValidationMessages.GRAPH_NAME_REQUIRED)
    @Size(max = GraphConstants.MAX_NAME_LENGTH, message = ValidationMessages.GRAPH_NAME_TOO_LONG)
    private String name;

    private String parentGraphId;

    @NotNull(message = ValidationMessages.GRAPH_REV_REQUIRED)
    private Integer rev;

    @NotNull(message = ValidationMessages.GRAPH_CONTENT_REQUIRED)
    private JsonNode content;
}
