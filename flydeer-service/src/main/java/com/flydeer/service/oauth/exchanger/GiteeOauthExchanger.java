package com.flydeer.service.oauth.exchanger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flydeer.service.oauth.config.GitOauthConfig;
import com.flydeer.service.oauth.config.GiteeOauthConfig;
import com.flydeer.service.oauth.config.OauthConfig;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Component("GITEE")
public class GiteeOauthExchanger extends GitOauthExchanger {

    private final GiteeOauthConfig giteeOauthConfig;

    public GiteeOauthExchanger(OauthConfig oauthConfig,
                               RestClient restClient,
                               ObjectMapper mapper,
                               GiteeOauthConfig giteeOauthConfig) {
        super(oauthConfig, restClient, mapper);
        this.giteeOauthConfig = giteeOauthConfig;
    }

    @Override
    protected String tokenBody(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", giteeOauthConfig.getClientId());
        form.add("client_secret", giteeOauthConfig.getClientSecret());
        form.add("code", code);
        form.add("redirect_uri", giteeOauthConfig.getRedirectUri());
        return restClient.post()
            .uri(URI.create(giteeOauthConfig.getTokenUrl()))
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(form)
            .retrieve()
            .body(String.class);
    }

    @Override
    public String userBody(String accessToken) {
        URI uri = UriComponentsBuilder
            .fromUriString(giteeOauthConfig.getUserUrl())
            .queryParam("access_token", accessToken)
            .build()
            .toUri();
        return restClient
            .get()
            .uri(uri)
            .retrieve()
            .body(String.class);
    }

    @Override
    protected GitOauthConfig getGitOauthConfig() {
        return giteeOauthConfig;
    }
}
