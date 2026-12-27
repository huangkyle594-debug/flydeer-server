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
public class AtlasVO {

    private Long id;

    private String name;

    private String description;

    private Long authorId;

    private String authorName;

    private String status;

    private List<String> tags;

    private Long createdAt;

    private Long updatedAt;

    private Boolean editable;
}
