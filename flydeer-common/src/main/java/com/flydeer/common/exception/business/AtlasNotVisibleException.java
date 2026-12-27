package com.flydeer.common.exception.business;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.notfound.NotFoundException;

public class AtlasNotVisibleException extends NotFoundException {

    public AtlasNotVisibleException() {
        super(ErrorCodes.ATLAS_NOT_VISIBLE, ErrorMessages.ATLAS_NOT_VISIBLE);
    }
}
