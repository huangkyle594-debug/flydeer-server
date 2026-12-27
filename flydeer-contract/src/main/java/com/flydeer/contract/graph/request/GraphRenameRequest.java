package com.flydeer.contract.graph.request;

import com.flydeer.common.constants.GraphConstants;
import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class GraphRenameRequest extends ApiRequest {

    @NotBlank(message = ValidationMessages.GRAPH_ID_REQUIRED)
    private String graphId;

    @NotBlank(message = ValidationMessages.GRAPH_NAME_REQUIRED)
    @Size(max = GraphConstants.MAX_NAME_LENGTH, message = ValidationMessages.GRAPH_NAME_TOO_LONG)
    private String name;
}
