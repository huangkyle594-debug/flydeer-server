package com.flydeer.common.config;

import com.flydeer.common.constants.ConfigPrefixes;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = ConfigPrefixes.PHONE)
public class PhoneConfig {

    @NotBlank
    private String phoneHashSalt;
}
