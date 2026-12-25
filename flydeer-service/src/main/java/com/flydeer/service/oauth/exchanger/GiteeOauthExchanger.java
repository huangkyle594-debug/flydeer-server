package com.flydeer.service.oauth.exchanger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flydeer.contract.user.enums.LoginChannelEnum;
import com.flydeer.service.oauth.config.GiteeOauthConfig;
import com.flydeer.service.oauth.config.OauthConfig;
import com.flydeer.service.oauth.config.OauthProviderConfig;
import java.net.URI;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class GiteeOauthExchanger extends AbstractOauthExchanger {

    private final GiteeOauthConfig giteeOauthConfig;

    public GiteeOauthExchanger(
            OauthConfig oauthConfig,
            @Qualifier("oauthRestClient") RestClient restClient,
            ObjectMapper mapper,
            GiteeOauthConfig giteeOauthConfig) {
        super(oauthConfig, restClient, mapper);
        this.giteeOauthConfig = giteeOauthConfig;
    }

    @Override
    public LoginChannelEnum channel() {
        return LoginChannelEnum.GITEE;
    }

    @Override
    protected String tokenBody(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", giteeOauthConfig.getClientId());
        form.add("client_secret", giteeOauthConfig.getClientSecret());
        form.add("code", code);
        form.add("redirect_uri", redirectUri());
        return restClient
                .post()
                .uri(URI.create(giteeOauthConfig.getTokenUrl()))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(String.class);
    }

    @Override
    public String userBody(String accessToken) {
        URI uri = UriComponentsBuilder.fromUriString(giteeOauthConfig.getUserUrl())
                .queryParam("access_token", accessToken)
                .encode()
                .build()
                .toUri();
        return restClient.get().uri(uri).retrieve().body(String.class);
    }

    @Override
    protected OauthProviderConfig getOauthProviderConfig() {
        return giteeOauthConfig;
    }
}
