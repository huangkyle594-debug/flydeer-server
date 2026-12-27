package com.flydeer.contract.graph.request;

import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class GraphIdRequest extends ApiRequest {

    @NotBlank(message = ValidationMessages.GRAPH_ID_REQUIRED)
    private String graphId;
}
