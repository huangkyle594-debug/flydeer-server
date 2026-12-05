package com.flydeer.service.oauth.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IssuedToken {
    private String accessToken;
    private String refreshToken;

    public static IssuedToken of(String accessToken, String refreshToken) {
        IssuedToken token = new IssuedToken();
        token.setAccessToken(accessToken);
        token.setRefreshToken(refreshToken);
        return token;
    }
}
