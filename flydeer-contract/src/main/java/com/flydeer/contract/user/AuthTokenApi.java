package com.flydeer.contract.user;

import com.flydeer.common.exception.auth.AccessTokenParseException;
import com.flydeer.contract.user.vo.AccessTokenContext;

/**
 * Parses Access Tokens for the HTTP auth layer. Keeps controllers off JWT implementation types.
 */
public interface AuthTokenApi {

    AccessTokenContext parseAccessToken(String accessToken) throws AccessTokenParseException;
}
