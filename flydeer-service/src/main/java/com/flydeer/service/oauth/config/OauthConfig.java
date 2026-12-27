package com.flydeer.service.oauth.config;

import com.flydeer.common.constants.ConfigPrefixes;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = ConfigPrefixes.OAUTH)
public class OauthConfig {

    private String secret;
    private Long timeout;
    private String callbackBaseUrl;
}
