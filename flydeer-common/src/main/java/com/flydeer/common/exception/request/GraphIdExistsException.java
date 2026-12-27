package com.flydeer.common.exception.request;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;

public class GraphIdExistsException extends ConflictException {

    public GraphIdExistsException() {
        super(ErrorCodes.GRAPH_ID_EXISTS, ErrorMessages.GRAPH_ID_EXISTS);
    }

    public GraphIdExistsException(String message) {
        super(ErrorCodes.GRAPH_ID_EXISTS, message);
    }
}
