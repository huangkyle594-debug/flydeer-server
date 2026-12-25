package com.flydeer.contract.user.request;

import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DelegationIdRequest extends ApiRequest {

    @NotNull(message = "委托ID不能为空")
    private Long delegationId;

    public DelegationIdRequest(ApiRequest auth) {
        super(auth);
    }
}
