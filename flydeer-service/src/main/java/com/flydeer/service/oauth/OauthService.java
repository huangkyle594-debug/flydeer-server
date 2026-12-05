package com.flydeer.service.oauth;

import com.flydeer.common.exception.auth.OauthExchangeException;
import com.flydeer.common.exception.auth.OauthUrlBuildException;
import com.flydeer.common.exception.auth.OauthValidateException;
import com.flydeer.contract.user.enums.LoginChannelEnum;
import com.flydeer.service.oauth.exchanger.OauthExchanger;
import com.flydeer.service.oauth.model.OauthUserRecord;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@AllArgsConstructor
public class OauthService {

    private final Map<String, OauthExchanger> exchangerMap;

    public String buildAuthorizeUrl(LoginChannelEnum channel) throws OauthUrlBuildException {
        try {
            return exchangerMap.get(channel.name()).buildAuthorizeUrl();
        } catch (Exception e) {
            throw new OauthUrlBuildException();
        }
    }

    public void validateState(LoginChannelEnum channel, String state) throws OauthValidateException {
        try {
            exchangerMap.get(channel.name()).validateState(state);
        } catch (Exception e) {
            throw new OauthValidateException();
        }
    }

    public OauthUserRecord exchange(LoginChannelEnum channel, String code) throws OauthExchangeException {
        try {
            return exchangerMap.get(channel.name()).exchange(code);
        } catch (Exception e) {
            log.warn("oauth exchange failed, channel={}", channel, e);
            throw new OauthExchangeException();
        }
    }
}
