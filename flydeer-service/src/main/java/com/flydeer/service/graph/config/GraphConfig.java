package com.flydeer.service.graph.config;

import com.flydeer.common.constants.ConfigPrefixes;
import com.flydeer.common.constants.GraphConstants;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = ConfigPrefixes.GRAPH)
public class GraphConfig {

    /** Max serialized size of a single graph content JSON, in bytes. */
    private int maxContentBytes =
            GraphConstants.DEFAULT_MAX_CONTENT_MB * GraphConstants.BYTES_PER_KB * GraphConstants.BYTES_PER_KB;

    /** Max total serialized size for batch-save, in bytes. */
    private int maxBatchBytes =
            GraphConstants.DEFAULT_MAX_BATCH_MB * GraphConstants.BYTES_PER_KB * GraphConstants.BYTES_PER_KB;

    /** Max total serialized size for list-content response, in bytes. */
    private int maxListContentBytes =
            GraphConstants.DEFAULT_MAX_LIST_CONTENT_MB * GraphConstants.BYTES_PER_KB * GraphConstants.BYTES_PER_KB;

    private int maxBatchSize = GraphConstants.MAX_BATCH_SIZE;

    private int maxParentChainDepth = GraphConstants.DEFAULT_MAX_PARENT_CHAIN_DEPTH;
}
