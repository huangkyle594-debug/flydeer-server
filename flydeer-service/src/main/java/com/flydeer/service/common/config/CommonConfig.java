package com.flydeer.service.common.config;

import com.flydeer.common.constants.ConfigPrefixes;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = ConfigPrefixes.COMMON)
public class CommonConfig {

    /**
     * Site-wide notice text.
     */
    private String notice;
}
