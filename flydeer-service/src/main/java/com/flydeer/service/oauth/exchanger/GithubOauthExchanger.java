package com.flydeer.service.oauth.exchanger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flydeer.common.constants.BeanNames;
import com.flydeer.common.constants.HttpConstants;
import com.flydeer.common.constants.OauthConstants;
import com.flydeer.contract.user.enums.LoginChannelEnum;
import com.flydeer.service.oauth.config.GithubOauthConfig;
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
public class GithubOauthExchanger extends AbstractOauthExchanger {

    private final GithubOauthConfig githubOauthConfig;

    public GithubOauthExchanger(
            OauthConfig oauthConfig,
            @Qualifier(BeanNames.OAUTH_REST_CLIENT) RestClient restClient,
            ObjectMapper mapper,
            GithubOauthConfig githubOauthConfig) {
        super(oauthConfig, restClient, mapper);
        this.githubOauthConfig = githubOauthConfig;
    }

    @Override
    public LoginChannelEnum channel() {
        return LoginChannelEnum.GITHUB;
    }

    @Override
    public String tokenBody(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add(OauthConstants.PARAM_CLIENT_ID, githubOauthConfig.getClientId());
        form.add(OauthConstants.PARAM_CLIENT_SECRET, githubOauthConfig.getClientSecret());
        form.add(OauthConstants.PARAM_CODE, code);
        form.add(OauthConstants.PARAM_REDIRECT_URI, redirectUri());
        return restClient
                .post()
                .uri(URI.create(githubOauthConfig.getTokenUrl()))
                .header(HttpConstants.HEADER_ACCEPT, HttpConstants.MEDIA_TYPE_JSON)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(String.class);
    }

    @Override
    public String userBody(String accessToken) {
        URI uri = UriComponentsBuilder.fromUriString(githubOauthConfig.getUserUrl())
                .build()
                .toUri();
        return restClient
                .get()
                .uri(uri)
                .header(HttpConstants.HEADER_AUTHORIZATION, HttpConstants.BEARER_PREFIX + accessToken)
                .header(HttpConstants.HEADER_ACCEPT, HttpConstants.MEDIA_TYPE_GITHUB_JSON)
                .retrieve()
                .body(String.class);
    }

    @Override
    protected OauthProviderConfig getOauthProviderConfig() {
        return githubOauthConfig;
    }
}
