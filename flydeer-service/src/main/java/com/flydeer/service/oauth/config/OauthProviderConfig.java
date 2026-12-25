package com.flydeer.service.oauth.config;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OauthProviderConfig {
    private String clientId;
    private String clientSecret;
    private String authorizeUrl;
    private String tokenUrl;
    private String userUrl;
    private String scope;
}
