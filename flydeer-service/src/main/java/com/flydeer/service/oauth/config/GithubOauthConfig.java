package com.flydeer.service.oauth.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.oauth.github")
public class GithubOauthConfig extends OauthProviderConfig {}
