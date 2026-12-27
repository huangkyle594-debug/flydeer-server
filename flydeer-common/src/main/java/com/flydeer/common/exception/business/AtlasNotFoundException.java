package com.flydeer.common.exception.business;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.notfound.NotFoundException;

public class AtlasNotFoundException extends NotFoundException {

    public AtlasNotFoundException() {
        super(ErrorCodes.ATLAS_NOT_FOUND, ErrorMessages.ATLAS_NOT_FOUND);
    }
}
