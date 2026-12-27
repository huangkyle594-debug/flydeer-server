package com.flydeer.common.exception.request;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;
import lombok.Getter;

@Getter
public class GraphRevConflictException extends ConflictException {

    private final int rev;

    public GraphRevConflictException(int rev) {
        super(ErrorCodes.GRAPH_REV_CONFLICT, ErrorMessages.GRAPH_REV_CONFLICT);
        this.rev = rev;
    }
}
