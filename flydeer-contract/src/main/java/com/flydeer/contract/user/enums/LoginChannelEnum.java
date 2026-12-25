package com.flydeer.contract.user.enums;

import com.flydeer.common.exception.request.OauthProviderInvalidException;
import java.util.Locale;

/**
 * Login / identity channel. Each channel produces a separate user row.
 */
public enum LoginChannelEnum {
    GITEE,
    GITHUB,
    PHONE;

    public boolean oauth() {
        return this == GITEE || this == GITHUB;
    }

    public String pathValue() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static LoginChannelEnum requireOauthProvider(String provider) throws OauthProviderInvalidException {
        if (provider == null) {
            throw new OauthProviderInvalidException();
        }
        return switch (provider.toLowerCase(Locale.ROOT)) {
            case "gitee" -> GITEE;
            case "github" -> GITHUB;
            default -> throw new OauthProviderInvalidException();
        };
    }
}
