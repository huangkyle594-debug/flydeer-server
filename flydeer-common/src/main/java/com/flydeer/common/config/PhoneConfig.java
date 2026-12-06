package com.flydeer.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.phone")
public class PhoneConfig {

    private String phoneHashSalt;
}
