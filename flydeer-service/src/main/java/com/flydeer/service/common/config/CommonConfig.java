package com.flydeer.service.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.common")
public class CommonConfig {

    /**
     * Site-wide notice text.
     */
    private String notice;
}
