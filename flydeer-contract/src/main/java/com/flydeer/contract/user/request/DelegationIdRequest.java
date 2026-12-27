package com.flydeer.contract.user.request;

import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DelegationIdRequest extends ApiRequest {

    @NotNull(message = ValidationMessages.DELEGATION_ID_REQUIRED)
    private Long delegationId;
}
