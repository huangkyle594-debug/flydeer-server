package com.flydeer.common.constants;

public final class GraphConstants {

    public static final String ID_REGEX = "^gph_[0-9a-f]{12}$";
    public static final int MAX_NAME_LENGTH = 64;
    public static final int MAX_BATCH_SIZE = 20;
    public static final int INITIAL_REV = 0;
    public static final int FIRST_REV = 1;
    public static final int NOT_DELETED = 0;
    public static final int MISSING_REV = -1;
    public static final int BYTES_PER_KB = 1024;
    public static final int DEFAULT_MAX_CONTENT_MB = 2;
    public static final int DEFAULT_MAX_BATCH_MB = 8;
    public static final int DEFAULT_MAX_LIST_CONTENT_MB = 20;
    public static final int DEFAULT_MAX_PARENT_CHAIN_DEPTH = 100;
    public static final String CONTENT_NODES = "nodes";
    public static final String CONTENT_EDGES = "edges";
    public static final String JSONB_TYPE = "jsonb";

    private GraphConstants() {}
}
