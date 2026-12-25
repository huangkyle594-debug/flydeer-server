package com.flydeer.contract.atlas.request;

import com.flydeer.contract.atlas.enums.AtlasPermissionScopeEnum;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.Max;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AtlasListRequest extends ApiRequest {

    private String keyword;

    private AtlasPermissionScopeEnum scope;

    private List<String> tags;

    private String status;

    private String orderBy = "id";

    private Boolean isAsc = true;

    @Max(value = 100, message = "最大查询100页")
    private Integer page = 1;

    @Max(value = 100, message = "分页查询最大值为100")
    private Integer pageSize = 10;

    public AtlasListRequest(ApiRequest auth) {
        super(auth);
    }
}
