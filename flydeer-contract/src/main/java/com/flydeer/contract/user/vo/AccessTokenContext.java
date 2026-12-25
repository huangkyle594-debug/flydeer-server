package com.flydeer.contract.user.vo;

import com.flydeer.contract.user.enums.UserStatusEnum;

public record AccessTokenContext(Long userId, boolean verified, int status, String name) {

    public boolean active() {
        return UserStatusEnum.STATUS_ACTIVE.getCode().equals(status);
    }
}
