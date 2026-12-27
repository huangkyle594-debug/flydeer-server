package com.flydeer.common.exception.business;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.notfound.NotFoundException;

public class GraphNotFoundException extends NotFoundException {

    public GraphNotFoundException() {
        super(ErrorCodes.GRAPH_NOT_FOUND, ErrorMessages.GRAPH_NOT_FOUND);
    }
}
