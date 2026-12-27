package com.flydeer.common.config;

import com.flydeer.common.constants.ConfigPrefixes;
import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = ConfigPrefixes.JWT)
public class JwtTokenConfig {

    private String secret;
    private Duration accessTokenTtl;
    private Duration refreshTokenTtl;

    private String refreshCookieName;
    private Boolean refreshCookieSecure;
    private String refreshCookiePath;

    private String redirectUrl;
}
