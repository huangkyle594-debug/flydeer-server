package com.flydeer.contract.user.request;

import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateDelegationRequest extends ApiRequest {

    @NotNull(message = "用户ID不能为空")
    private Long delegatedUserId;

    public CreateDelegationRequest(ApiRequest auth) {
        super(auth);
    }
}
