package com.flydeer.common.exception.request;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;

public class GraphContentTooLargeException extends BadRequestException {

    public GraphContentTooLargeException(String message) {
        super(ErrorCodes.GRAPH_CONTENT_TOO_LARGE, message);
    }

    public GraphContentTooLargeException() {
        this(ErrorMessages.GRAPH_CONTENT_TOO_LARGE);
    }
}
