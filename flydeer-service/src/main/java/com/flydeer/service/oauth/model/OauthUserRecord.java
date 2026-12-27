package com.flydeer.service.oauth.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OauthUserRecord {

    private String channelUid;

    private String username;

    private String avatarUrl;

    private String bio;
}
