package com.flydeer.repository.mysql.config;

import com.flydeer.common.constants.ConfigPrefixes;
import com.flydeer.common.constants.IdConstants;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = ConfigPrefixes.ID)
public class IdGenerateConfig {

    /**
     * 0–1023, from {@code WORKER_ID}. Each running process must use a distinct value.
     */
    private int workerId = IdConstants.DEFAULT_WORKER_ID;

    /**
     * Snowflake epoch, millis. Fixed for the life of issued ids.
     */
    private long epoch = IdConstants.DEFAULT_EPOCH_MILLIS;
}
