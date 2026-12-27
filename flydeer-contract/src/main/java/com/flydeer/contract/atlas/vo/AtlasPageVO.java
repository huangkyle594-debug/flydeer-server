package com.flydeer.contract.atlas.vo;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AtlasPageVO {

    private List<AtlasListItemVO> items;

    private boolean hasMore;

    private long total;
}
