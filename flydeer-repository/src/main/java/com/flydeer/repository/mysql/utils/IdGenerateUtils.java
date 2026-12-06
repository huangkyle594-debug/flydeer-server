package com.flydeer.repository.mysql.utils;

import com.flydeer.repository.mysql.config.IdGenerateConfig;
import org.springframework.stereotype.Component;

/**
 * Twitter snowflake: 41-bit timestamp delta, 10-bit worker, 12-bit sequence.
 * Does not read the database.
 */
@Component
public class IdGenerateUtils {

    private static final int WORKER_BITS = 10;
    private static final int SEQUENCE_BITS = 12;
    private static final long MAX_WORKER_ID = (1L << WORKER_BITS) - 1;
    private static final long MAX_SEQUENCE = (1L << SEQUENCE_BITS) - 1;
    private static final long WORKER_SHIFT = SEQUENCE_BITS;
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_BITS;

    private final long workerId;
    private final long epoch;

    private long sequence;
    private long lastTimestamp = -1L;

    public IdGenerateUtils(IdGenerateConfig idGenerateConfig) {
        int configuredWorkerId = idGenerateConfig.getWorkerId();
        if (configuredWorkerId < 0 || configuredWorkerId > MAX_WORKER_ID) {
            throw new IllegalStateException("app.id.worker-id must be 0-" + MAX_WORKER_ID);
        }
        long configuredEpoch = idGenerateConfig.getEpoch();
        if (configuredEpoch <= 0 || configuredEpoch >= System.currentTimeMillis()) {
            throw new IllegalStateException("app.id.epoch must be a past timestamp in millis");
        }
        this.workerId = configuredWorkerId;
        this.epoch = configuredEpoch;
    }

    public synchronized long nextUserId() {
        long timestamp = System.currentTimeMillis();
        if (timestamp < lastTimestamp) {
            timestamp = waitUntil(lastTimestamp);
        }
        if (timestamp == lastTimestamp) {
            sequence = (sequence + 1) & MAX_SEQUENCE;
            if (sequence == 0) {
                timestamp = waitNextMillis(timestamp);
            }
        } else {
            sequence = 0L;
        }
        lastTimestamp = timestamp;
        return ((timestamp - epoch) << TIMESTAMP_SHIFT)
            | (workerId << WORKER_SHIFT)
            | sequence;
    }

    private long waitNextMillis(long timestamp) {
        long now = System.currentTimeMillis();
        while (now <= timestamp) {
            now = System.currentTimeMillis();
        }
        return now;
    }

    private long waitUntil(long timestamp) {
        long now = System.currentTimeMillis();
        while (now < timestamp) {
            try {
                Thread.sleep(timestamp - now);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("interrupted while waiting for clock", ex);
            }
            now = System.currentTimeMillis();
        }
        return now;
    }
}
