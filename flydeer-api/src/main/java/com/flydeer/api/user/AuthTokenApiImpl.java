package com.flydeer.api.user;

import com.flydeer.common.exception.auth.AccessTokenParseException;
import com.flydeer.contract.user.AuthTokenApi;
import com.flydeer.contract.user.vo.AccessTokenContext;
import com.flydeer.service.auth.jwt.AccessTokenClaims;
import com.flydeer.service.auth.jwt.JwtTokenService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthTokenApiImpl implements AuthTokenApi {

    private final JwtTokenService jwtTokenService;

    @Override
    public AccessTokenContext parseAccessToken(String accessToken) throws AccessTokenParseException {
        AccessTokenClaims claims = jwtTokenService.parseAccessToken(accessToken);
        return new AccessTokenContext(claims.getUserId(), claims.isVerified(), claims.getStatus(), claims.getName());
    }
}
