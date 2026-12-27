package com.flydeer.contract.user.request;

import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RefreshTokenRequest extends ApiRequest {

    @NotBlank(message = ValidationMessages.AUTH_REQUIRED)
    private String refreshToken;
}
