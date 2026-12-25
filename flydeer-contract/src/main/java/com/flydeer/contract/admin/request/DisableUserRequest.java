package com.flydeer.contract.admin.request;

import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DisableUserRequest extends ApiRequest {

    /** Target user id to disable; filled from the path. */
    @NotNull(message = "用户ID不能为空")
    private Long userIdToDisable;

    public DisableUserRequest(ApiRequest auth) {
        super(auth);
    }
}
