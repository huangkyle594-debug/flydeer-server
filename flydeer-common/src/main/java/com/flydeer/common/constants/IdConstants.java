package com.flydeer.common.constants;

public final class IdConstants {

    public static final int WORKER_BITS = 10;
    public static final int SEQUENCE_BITS = 12;
    public static final int DEFAULT_WORKER_ID = 1;
    public static final long DEFAULT_EPOCH_MILLIS = 1704067200000L;
    public static final String WORKER_ID_RANGE_ERROR = "app.id.worker-id must be 0-";
    public static final String EPOCH_ERROR = "app.id.epoch must be a past timestamp in millis";
    public static final String CLOCK_INTERRUPTED = "interrupted while waiting for clock";

    private IdConstants() {}
}
