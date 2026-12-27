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
public class CreateDelegationRequest extends ApiRequest {

    @NotNull(message = ValidationMessages.USER_ID_REQUIRED)
    private Long delegatedUserId;
}
