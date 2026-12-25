package com.flydeer.common.exception.request;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;
import lombok.Getter;

@Getter
public class GraphRevConflictException extends ConflictException {

    private final int rev;

    public GraphRevConflictException(int rev) {
        super(ErrorCodes.GRAPH_REV_CONFLICT, "图已被修改，请刷新后重试");
        this.rev = rev;
    }
}
