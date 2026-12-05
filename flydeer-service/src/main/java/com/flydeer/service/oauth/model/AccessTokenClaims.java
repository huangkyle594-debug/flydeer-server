package com.flydeer.service.oauth.model;

import com.flydeer.contract.user.enums.UserStatusEnum;

public record AccessTokenClaims(long userId, boolean verified, int status, String name) {

    public boolean active() {
        return UserStatusEnum.STATUS_ACTIVE.getCode().equals(status);
    }
}
