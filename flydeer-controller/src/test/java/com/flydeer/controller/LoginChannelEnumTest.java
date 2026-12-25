package com.flydeer.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.flydeer.common.exception.request.OauthProviderInvalidException;
import com.flydeer.contract.user.enums.LoginChannelEnum;
import org.junit.jupiter.api.Test;

class LoginChannelEnumTest {

    @Test
    void requireOauthProviderAcceptsGiteeAndGithub() throws Exception {
        assertThat(LoginChannelEnum.requireOauthProvider("gitee")).isEqualTo(LoginChannelEnum.GITEE);
        assertThat(LoginChannelEnum.requireOauthProvider("GitHub")).isEqualTo(LoginChannelEnum.GITHUB);
    }

    @Test
    void requireOauthProviderRejectsPhoneAndUnknown() {
        assertThatThrownBy(() -> LoginChannelEnum.requireOauthProvider("phone"))
                .isInstanceOf(OauthProviderInvalidException.class);
        assertThatThrownBy(() -> LoginChannelEnum.requireOauthProvider("wechat"))
                .isInstanceOf(OauthProviderInvalidException.class);
    }
}
