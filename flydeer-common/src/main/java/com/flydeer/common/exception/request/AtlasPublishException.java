package com.flydeer.common.exception.request;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.conflict.ConflictException;

public class AtlasPublishException extends ConflictException {

    public AtlasPublishException() {
        super(ErrorCodes.ATLAS_PUBLISH_STATE, "仅草稿状态的图集才可提交审核");
    }
}
