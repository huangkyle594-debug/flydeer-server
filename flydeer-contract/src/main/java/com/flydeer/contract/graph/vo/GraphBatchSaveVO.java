package com.flydeer.contract.graph.vo;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GraphBatchSaveVO {

    private int okCount;

    private List<GraphSaveResultVO> results;
}
