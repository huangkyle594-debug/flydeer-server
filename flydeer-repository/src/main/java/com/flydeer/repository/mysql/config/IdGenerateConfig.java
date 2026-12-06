package com.flydeer.repository.mysql.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.id")
public class IdGenerateConfig {

    /**
     * 0–1023, from {@code WORKER_ID}. Each running process must use a distinct value.
     */
    private int workerId = 1;

    /**
     * Snowflake epoch, millis. Fixed for the life of issued ids.
     */
    private long epoch = 1704067200000L;
}
