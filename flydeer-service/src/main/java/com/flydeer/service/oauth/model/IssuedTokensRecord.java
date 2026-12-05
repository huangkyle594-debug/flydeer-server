package com.flydeer.service.oauth.model;

public record IssuedTokensRecord(String accessToken, String refreshToken, long expiresInSeconds) {
}
