package com.flydeer.common.exception.request;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;

public class AtlasApproveException extends ConflictException {

    public AtlasApproveException() {
        super(ErrorCodes.ATLAS_APPROVE_STATE, ErrorMessages.ATLAS_APPROVE_STATE);
    }
}
