package com.flydeer.contract.user.request;

import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import com.flydeer.contract.user.enums.LoginChannelEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OauthCallbackRequest extends ApiRequest {

    @NotNull(message = ValidationMessages.CHANNEL_UNKNOWN)
    private LoginChannelEnum channel;

    @NotBlank(message = ValidationMessages.OAUTH_CODE_REQUIRED)
    private String code;

    @NotBlank(message = ValidationMessages.OAUTH_STATE_REQUIRED)
    private String state;
}
