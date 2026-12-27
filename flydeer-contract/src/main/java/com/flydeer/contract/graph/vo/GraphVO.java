package com.flydeer.contract.graph.vo;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GraphVO {

    private String graphId;

    private Long atlasId;

    private String name;

    private String parentGraphId;

    private Integer nodeCount;

    private Integer rev;

    private Long createdAt;

    private Long updatedAt;

    private JsonNode content;
}
