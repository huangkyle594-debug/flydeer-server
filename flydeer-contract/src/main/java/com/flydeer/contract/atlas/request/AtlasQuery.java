package com.flydeer.contract.atlas.request;

import com.flydeer.contract.atlas.enums.AtlasPermissionScopeEnum;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AtlasQuery {

    private String keyword;

    private AtlasPermissionScopeEnum scope;

    private List<String> tags;

    private String status;

    /**
     * 后端赋值，前端无需关注
     */
    private Boolean visible;
}
