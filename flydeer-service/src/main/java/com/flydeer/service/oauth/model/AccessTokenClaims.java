package com.flydeer.service.oauth.model;

import com.flydeer.contract.user.enums.UserStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccessTokenClaims {

    private long userId;
    private boolean verified;
    private int status;
    private String name;

    public boolean active() {
        return UserStatusEnum.STATUS_ACTIVE.getCode().equals(status);
    }

    public static AccessTokenClaims of(long userId, String name, boolean verified, int status) {
        AccessTokenClaims claims = new AccessTokenClaims();
        claims.setUserId(userId);
        claims.setName(name);
        claims.setVerified(verified);
        claims.setStatus(status);
        return claims;
    }
}
