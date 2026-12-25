package com.flydeer.contract.user.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;

public record ProfileUpdateVO(
        UserProfileVO profile,
        String accessToken,
        @JsonIgnore String refreshToken) {}
