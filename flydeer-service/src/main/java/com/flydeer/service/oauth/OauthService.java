package com.flydeer.service.oauth;

import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.exception.auth.OauthExchangeException;
import com.flydeer.common.exception.auth.OauthUrlBuildException;
import com.flydeer.common.exception.auth.OauthValidateException;
import com.flydeer.contract.user.enums.LoginChannelEnum;
import com.flydeer.service.oauth.exchanger.OauthExchanger;
import com.flydeer.service.oauth.model.OauthUserRecord;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OauthService {

    private final Map<LoginChannelEnum, OauthExchanger> exchangers;

    public OauthService(List<OauthExchanger> exchangerList) {
        Map<LoginChannelEnum, OauthExchanger> mapped = new EnumMap<>(LoginChannelEnum.class);
        for (OauthExchanger exchanger : exchangerList) {
            mapped.put(exchanger.channel(), exchanger);
        }
        this.exchangers = Map.copyOf(mapped);
    }

    public String buildAuthorizeUrl(LoginChannelEnum channel) throws OauthUrlBuildException {
        try {
            return require(channel).buildAuthorizeUrl();
        } catch (Exception e) {
            throw new OauthUrlBuildException();
        }
    }

    public void validateState(LoginChannelEnum channel, String state) throws OauthValidateException {
        try {
            require(channel).validateState(state);
        } catch (Exception e) {
            throw new OauthValidateException();
        }
    }

    public OauthUserRecord exchange(LoginChannelEnum channel, String code) throws OauthExchangeException {
        try {
            return require(channel).exchange(code);
        } catch (Exception e) {
            log.warn("oauth exchange failed, channel={}", channel, e);
            throw new OauthExchangeException();
        }
    }

    private OauthExchanger require(LoginChannelEnum channel) {
        OauthExchanger exchanger = exchangers.get(channel);
        if (exchanger == null) {
            throw new IllegalArgumentException(ErrorMessages.OAUTH_CHANNEL_UNSUPPORTED_PREFIX + channel);
        }
        return exchanger;
    }
}
