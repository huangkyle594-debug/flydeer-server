package com.flydeer.common.exception.business;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.notfound.NotFoundException;

public class GraphNotFoundException extends NotFoundException {

    public GraphNotFoundException() {
        super(ErrorCodes.GRAPH_NOT_FOUND, "图不存在或无权操作");
    }
}
