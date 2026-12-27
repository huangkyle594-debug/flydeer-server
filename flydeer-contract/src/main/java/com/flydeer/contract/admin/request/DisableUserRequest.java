package com.flydeer.contract.admin.request;

import com.flydeer.common.constants.ValidationMessages;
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
    @NotNull(message = ValidationMessages.USER_ID_REQUIRED)
    private Long userIdToDisable;
}
