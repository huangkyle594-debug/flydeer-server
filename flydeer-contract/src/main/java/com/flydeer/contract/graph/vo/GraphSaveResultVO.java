package com.flydeer.contract.graph.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GraphSaveResultVO {

    private String graphId;

    private boolean ok;

    private Integer rev;

    private int code;
}
