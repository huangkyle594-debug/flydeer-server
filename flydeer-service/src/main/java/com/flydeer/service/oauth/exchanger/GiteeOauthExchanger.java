package com.flydeer.service.oauth.exchanger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flydeer.common.constants.BeanNames;
import com.flydeer.common.constants.OauthConstants;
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
            @Qualifier(BeanNames.OAUTH_REST_CLIENT) RestClient restClient,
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
        form.add(OauthConstants.PARAM_GRANT_TYPE, OauthConstants.GRANT_AUTHORIZATION_CODE);
        form.add(OauthConstants.PARAM_CLIENT_ID, giteeOauthConfig.getClientId());
        form.add(OauthConstants.PARAM_CLIENT_SECRET, giteeOauthConfig.getClientSecret());
        form.add(OauthConstants.PARAM_CODE, code);
        form.add(OauthConstants.PARAM_REDIRECT_URI, redirectUri());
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
                .queryParam(OauthConstants.PARAM_ACCESS_TOKEN, accessToken)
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
