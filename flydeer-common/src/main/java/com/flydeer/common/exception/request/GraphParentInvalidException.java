package com.flydeer.common.exception.request;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;

public class GraphParentInvalidException extends BadRequestException {

    public GraphParentInvalidException() {
        super(ErrorCodes.GRAPH_PARENT_INVALID, ErrorMessages.GRAPH_PARENT_INVALID);
    }
}
