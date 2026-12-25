package com.flydeer.common.exception.request;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;

public class AtlasApproveException extends ConflictException {

    public AtlasApproveException() {
        super(ErrorCodes.ATLAS_APPROVE_STATE, "仅待审核状态的图集才可批准发布");
    }
}
