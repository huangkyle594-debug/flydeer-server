package com.flydeer.service.oauth.exchanger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flydeer.service.oauth.config.GitOauthConfig;
import com.flydeer.service.oauth.config.GithubOauthConfig;
import com.flydeer.service.oauth.config.OauthConfig;
import java.net.URI;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component("GITHUB")
public class GithubOauthExchanger extends GitOauthExchanger {

    private final GithubOauthConfig githubOauthConfig;

    public GithubOauthExchanger(
            OauthConfig oauthConfig,
            @Qualifier("oauthRestClient") RestClient restClient,
            ObjectMapper mapper,
            GithubOauthConfig githubOauthConfig) {
        super(oauthConfig, restClient, mapper);
        this.githubOauthConfig = githubOauthConfig;
    }

    @Override
    public String tokenBody(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", githubOauthConfig.getClientId());
        form.add("client_secret", githubOauthConfig.getClientSecret());
        form.add("code", code);
        form.add("redirect_uri", githubOauthConfig.getRedirectUri());
        return restClient
                .post()
                .uri(URI.create(githubOauthConfig.getTokenUrl()))
                .header("Accept", "application/json")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(String.class);
    }

    @Override
    public String userBody(String accessToken) {
        return restClient
                .get()
                .uri(URI.create(githubOauthConfig.getUserUrl()))
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "application/vnd.github+json")
                .retrieve()
                .body(String.class);
    }

    @Override
    protected GitOauthConfig getGitOauthConfig() {
        return githubOauthConfig;
    }
}
