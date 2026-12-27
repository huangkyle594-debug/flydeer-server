package com.flydeer.contract.user.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProfileUpdateVO {

    private UserProfileVO profile;

    private String accessToken;

    @JsonIgnore
    private String refreshToken;
}
