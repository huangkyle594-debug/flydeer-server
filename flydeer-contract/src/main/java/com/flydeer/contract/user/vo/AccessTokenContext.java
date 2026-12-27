package com.flydeer.contract.user.vo;

import com.flydeer.contract.user.enums.UserStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccessTokenContext {

    private Long userId;

    private boolean verified;

    private int status;

    private String name;

    public boolean active() {
        return UserStatusEnum.STATUS_ACTIVE.getCode().equals(status);
    }
}
