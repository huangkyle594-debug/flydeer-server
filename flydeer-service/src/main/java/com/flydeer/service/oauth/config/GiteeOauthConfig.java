package com.flydeer.service.oauth.config;

import com.flydeer.common.constants.ConfigPrefixes;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = ConfigPrefixes.OAUTH_GITEE)
public class GiteeOauthConfig extends OauthProviderConfig {}
