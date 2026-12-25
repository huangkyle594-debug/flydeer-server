package com.flydeer.service.options.user;

import com.flydeer.service.options.Options;

public class UserOptions extends Options<UserOption> {
    public static UserOptions option() {
        return new UserOptions();
    }

    public UserOptions requireActive() {
        add(UserOption.REQUIRE_ACTIVE);
        return this;
    }

    public Boolean hasRequireActive() {
        return contains(UserOption.REQUIRE_ACTIVE);
    }

    public UserOptions requireVerify() {
        add(UserOption.REQUIRE_VERIFY);
        return this;
    }

    public Boolean hasRequireVerify() {
        return contains(UserOption.REQUIRE_VERIFY);
    }
}
