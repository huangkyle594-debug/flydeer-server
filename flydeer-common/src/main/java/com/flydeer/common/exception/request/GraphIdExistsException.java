package com.flydeer.common.exception.request;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;

public class GraphIdExistsException extends ConflictException {

    public GraphIdExistsException() {
        super(ErrorCodes.GRAPH_ID_EXISTS, "图 ID 已存在");
    }

    public GraphIdExistsException(String message) {
        super(ErrorCodes.GRAPH_ID_EXISTS, message);
    }
}
