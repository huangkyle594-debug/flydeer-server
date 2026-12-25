package com.flydeer.common.exception.business;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.auth.ForbiddenException;

public class AtlasForbiddenException extends ForbiddenException {

    public AtlasForbiddenException() {
        super(ErrorCodes.ATLAS_FORBIDDEN, "无权操作该图集");
    }
}
