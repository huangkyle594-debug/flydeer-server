package com.flydeer.service.atlas.config;

import com.flydeer.common.constants.ConfigPrefixes;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = ConfigPrefixes.ATLAS)
public class AtlasConfig {

    /**
     * Preset tags returned by the tags API (order preserved).
     */
    private List<String> tags = new ArrayList<>();
}
