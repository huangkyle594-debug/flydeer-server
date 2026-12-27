package com.flydeer.contract.user.request;

import com.flydeer.common.constants.PhoneConstants;
import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class BindPhoneRequest extends ApiRequest {

    @NotBlank(message = ValidationMessages.PHONE_REQUIRED)
    @Pattern(regexp = PhoneConstants.CN_MOBILE_REGEX, message = ValidationMessages.PHONE_INVALID)
    private String phone;

    @NotBlank(message = ValidationMessages.SMS_CODE_REQUIRED)
    private String code;
}
