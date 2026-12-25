package com.flydeer.service.oauth.exchanger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.flydeer.common.exception.auth.OauthExchangeException;
import com.flydeer.common.exception.auth.OauthValidateException;
import com.flydeer.contract.user.enums.LoginChannelEnum;
import com.flydeer.service.oauth.model.OauthUserRecord;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public interface OauthExchanger {

    LoginChannelEnum channel();

    String buildAuthorizeUrl() throws NoSuchAlgorithmException, InvalidKeyException;

    void validateState(String state) throws OauthValidateException, NoSuchAlgorithmException, InvalidKeyException;

    OauthUserRecord exchange(String code) throws OauthExchangeException, JsonProcessingException;
}
