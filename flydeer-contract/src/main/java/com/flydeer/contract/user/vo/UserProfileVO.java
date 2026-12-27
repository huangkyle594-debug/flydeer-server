package com.flydeer.contract.user.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileVO {

    private Long userId;

    private String channel;

    private String name;

    private String avatarUrl;

    private String bio;

    private Boolean verified;

    private String phone;
}
