package com.flydeer.repository.mysql.entity;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserInfoEntity {
    private Long id;

    private String channel;

    private String channelUid;

    private String phone;

    private String phoneHash;

    private Integer verified;

    private String name;

    private String avatarUrl;

    private String bio;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
