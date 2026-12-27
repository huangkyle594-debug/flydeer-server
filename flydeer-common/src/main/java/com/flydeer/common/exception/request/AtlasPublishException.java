package com.flydeer.common.exception.request;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;

public class AtlasPublishException extends ConflictException {

    public AtlasPublishException() {
        super(ErrorCodes.ATLAS_PUBLISH_STATE, ErrorMessages.ATLAS_PUBLISH_STATE);
    }
}
