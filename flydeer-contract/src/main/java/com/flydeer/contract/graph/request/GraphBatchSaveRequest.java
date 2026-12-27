package com.flydeer.contract.graph.request;

import com.flydeer.common.constants.GraphConstants;
import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class GraphBatchSaveRequest extends ApiRequest {

    @NotNull(message = ValidationMessages.ATLAS_ID_REQUIRED)
    private Long atlasId;

    @NotEmpty(message = ValidationMessages.GRAPHS_REQUIRED)
    @Size(max = GraphConstants.MAX_BATCH_SIZE, message = ValidationMessages.GRAPH_BATCH_TOO_LARGE)
    @Valid
    private List<GraphBatchItemRequest> graphs;
}
