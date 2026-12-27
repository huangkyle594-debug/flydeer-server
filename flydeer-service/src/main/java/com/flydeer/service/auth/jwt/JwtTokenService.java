package com.flydeer.service.auth.jwt;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flydeer.common.config.JwtTokenConfig;
import com.flydeer.common.constants.JwtConstants;
import com.flydeer.common.exception.auth.AccessTokenParseException;
import com.flydeer.common.exception.auth.RefreshTokenParseException;
import com.flydeer.common.exception.auth.TokenIssueException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

@Service
@AllArgsConstructor
public class JwtTokenService {

    private final JwtTokenConfig jwtTokenConfig;
    private final ObjectMapper objectMapper;

    public IssuedToken issue(AccessTokenClaims claims) throws TokenIssueException {
        try {
            Instant now = Instant.now();
            Instant accessExp = now.plus(jwtTokenConfig.getAccessTokenTtl());
            Instant refreshExp = now.plus(jwtTokenConfig.getRefreshTokenTtl());
            String access = buildAccessToken(claims, now, accessExp);
            String refresh = buildRefreshToken(claims.getUserId(), now, refreshExp);
            return IssuedToken.of(access, refresh);
        } catch (Exception e) {
            throw new TokenIssueException();
        }
    }

    private String buildAccessToken(AccessTokenClaims claims, Instant iat, Instant exp) throws JsonProcessingException {
        String claim = objectMapper.writeValueAsString(claims);
        return Jwts.builder()
                .subject(String.valueOf(claims.getUserId()))
                .claim(JwtConstants.CLAIM_TYP, JwtConstants.TYP_ACCESS)
                .claim(JwtConstants.CLAIM_USER, claim)
                .issuedAt(Date.from(iat))
                .expiration(Date.from(exp))
                .signWith(secretKey())
                .compact();
    }

    private String buildRefreshToken(long userId, Instant iat, Instant exp) {
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim(JwtConstants.CLAIM_TYP, JwtConstants.TYP_REFRESH)
                .issuedAt(Date.from(iat))
                .expiration(Date.from(exp))
                .signWith(secretKey())
                .compact();
    }

    public AccessTokenClaims parseAccessToken(String accessToken) throws AccessTokenParseException {
        try {
            Claims claims = parseClaims(accessToken, JwtConstants.TYP_ACCESS);
            String claim = claims.get(JwtConstants.CLAIM_USER, String.class);
            return objectMapper.readValue(claim, AccessTokenClaims.class);
        } catch (Exception e) {
            throw new AccessTokenParseException();
        }
    }

    public Long parseRefreshToken(String refreshToken) throws RefreshTokenParseException {
        try {
            Claims claims = parseClaims(refreshToken, JwtConstants.TYP_REFRESH);
            return Long.parseLong(claims.getSubject());
        } catch (Exception e) {
            throw new RefreshTokenParseException();
        }
    }

    private Claims parseClaims(String token, String expectedType) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        String typ = claims.get(JwtConstants.CLAIM_TYP, String.class);
        Assert.isTrue(expectedType.equals(typ), JwtConstants.TOKEN_TYPE_ERROR);
        return claims;
    }

    private SecretKey secretKey() {
        byte[] bytes = jwtTokenConfig.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(bytes);
    }
}
