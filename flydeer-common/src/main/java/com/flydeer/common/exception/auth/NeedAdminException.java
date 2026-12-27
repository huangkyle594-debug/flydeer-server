package com.flydeer.common.exception.auth;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.ErrorCodes;

public class NeedAdminException extends ForbiddenException {

    public NeedAdminException() {
        super(ErrorCodes.NEED_ADMIN, ErrorMessages.NEED_ADMIN);
    }
}
