package com.flydeer.common.exception.request;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.notfound.NotFoundException;

public class AtlasNotPublishedException extends NotFoundException {

    public AtlasNotPublishedException() {
        super(ErrorCodes.ATLAS_NOT_PUBLISHED, ErrorMessages.ATLAS_NOT_PUBLISHED);
    }
}
