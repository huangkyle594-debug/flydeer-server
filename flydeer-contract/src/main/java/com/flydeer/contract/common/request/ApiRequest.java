package com.flydeer.contract.common.request;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Base request; auth fields are filled by {@code @AuthCheck} (optionally with {@code @RequestBody}).
 */
@Getter
@Setter
@NoArgsConstructor
public class ApiRequest {

    private Long userId;

    private boolean verified;

    /** Display name from Access Token claims. Distinct from resource {@code name} fields. */
    private String displayName;

    private List<Long> allUserIds;

    public ApiRequest(ApiRequest auth) {
        if (auth == null) {
            return;
        }
        this.userId = auth.userId;
        this.verified = auth.verified;
        this.displayName = auth.displayName;
        this.allUserIds = auth.allUserIds;
    }
}
