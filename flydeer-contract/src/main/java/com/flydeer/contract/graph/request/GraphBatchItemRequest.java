package com.flydeer.contract.graph.request;

import com.fasterxml.jackson.databind.JsonNode;
import com.flydeer.common.constants.GraphConstants;
import com.flydeer.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GraphBatchItemRequest {

    @NotBlank(message = ValidationMessages.GRAPH_ID_REQUIRED)
    private String graphId;

    @NotBlank(message = ValidationMessages.GRAPH_NAME_REQUIRED)
    @Size(max = GraphConstants.MAX_NAME_LENGTH, message = ValidationMessages.GRAPH_NAME_TOO_LONG)
    private String name;

    private String parentGraphId;

    @NotNull(message = ValidationMessages.GRAPH_REV_REQUIRED)
    private Integer rev;

    @NotNull(message = ValidationMessages.GRAPH_CONTENT_REQUIRED)
    private JsonNode content;
}
