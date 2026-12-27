package com.flydeer.service.oauth.exchanger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flydeer.common.constants.ApiPaths;
import com.flydeer.common.constants.CryptoConstants;
import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.constants.HttpConstants;
import com.flydeer.common.constants.OauthConstants;
import com.flydeer.common.constants.UserConstants;
import com.flydeer.service.oauth.config.OauthConfig;
import com.flydeer.service.oauth.config.OauthProviderConfig;
import com.flydeer.service.oauth.model.OauthUserRecord;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.AllArgsConstructor;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@AllArgsConstructor
public abstract class AbstractOauthExchanger implements OauthExchanger {

    private OauthConfig oauthConfig;
    protected RestClient restClient;
    protected ObjectMapper mapper;

    @Override
    public String buildAuthorizeUrl() throws NoSuchAlgorithmException, InvalidKeyException {
        OauthProviderConfig config = getOauthProviderConfig();
        String state = signState(
                channel().name() + OauthConstants.STATE_PAYLOAD_SEPARATOR + System.currentTimeMillis(),
                oauthConfig.getSecret());
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(config.getAuthorizeUrl())
                .queryParam(OauthConstants.PARAM_CLIENT_ID, config.getClientId())
                .queryParam(OauthConstants.PARAM_REDIRECT_URI, redirectUri())
                .queryParam(OauthConstants.PARAM_RESPONSE_TYPE, OauthConstants.RESPONSE_TYPE_CODE)
                .queryParam(OauthConstants.PARAM_STATE, state);
        if (StringUtils.hasText(config.getScope())) {
            builder.queryParam(OauthConstants.PARAM_SCOPE, config.getScope());
        }
        return builder.encode().build().toUriString();
    }

    @Override
    public void validateState(String state) throws NoSuchAlgorithmException, InvalidKeyException {
        Assert.hasText(state, ErrorMessages.OAUTH_STATE_MISSING);
        String[] parts = state.split(OauthConstants.STATE_SIGNATURE_SPLIT_REGEX, OauthConstants.STATE_PART_COUNT);
        Assert.isTrue(parts.length == OauthConstants.STATE_PART_COUNT, ErrorMessages.OAUTH_STATE_INVALID);
        String payload = parts[0];
        String signature = parts[1];
        byte[] expected = hmac(payload, oauthConfig.getSecret()).getBytes(StandardCharsets.UTF_8);
        byte[] actual = signature.getBytes(StandardCharsets.UTF_8);
        Assert.isTrue(MessageDigest.isEqual(expected, actual), ErrorMessages.OAUTH_STATE_SIGNATURE_INVALID);
        String[] payloadParts = payload.split(OauthConstants.STATE_PAYLOAD_SEPARATOR, OauthConstants.STATE_PART_COUNT);
        Assert.isTrue(
                payloadParts.length == OauthConstants.STATE_PART_COUNT, ErrorMessages.OAUTH_STATE_PAYLOAD_INVALID);
        Assert.isTrue(channel().name().equals(payloadParts[0]), ErrorMessages.OAUTH_STATE_CHANNEL_MISMATCH);
        long ts = Long.parseLong(payloadParts[1]);
        Assert.isTrue(System.currentTimeMillis() - ts <= oauthConfig.getTimeout(), ErrorMessages.OAUTH_STATE_EXPIRED);
    }

    @Override
    public OauthUserRecord exchange(String code) throws JsonProcessingException {
        String accessToken = fetchAccessToken(code);
        return fetchUser(accessToken);
    }

    public String fetchAccessToken(String code) throws JsonProcessingException {
        String body = tokenBody(code);
        JsonNode node = mapper.readTree(body);
        String token = text(node, OauthConstants.JSON_ACCESS_TOKEN);
        Assert.isTrue(StringUtils.hasText(token), ErrorMessages.OAUTH_TOKEN_MISSING);
        return token;
    }

    protected abstract OauthProviderConfig getOauthProviderConfig();

    protected abstract String tokenBody(String code);

    public OauthUserRecord fetchUser(String accessToken) throws JsonProcessingException {
        String body = userBody(accessToken);
        JsonNode node = mapper.readTree(body);
        String uid = firstNonBlank(text(node, OauthConstants.JSON_ID), text(node, OauthConstants.JSON_LOGIN));
        String username = firstNonBlank(
                text(node, OauthConstants.JSON_NAME),
                text(node, OauthConstants.JSON_LOGIN),
                UserConstants.DEFAULT_OAUTH_DISPLAY_NAME);
        String avatarUrl =
                firstNonBlank(text(node, OauthConstants.JSON_AVATAR_URL), text(node, OauthConstants.JSON_AVATAR));
        String bio = text(node, OauthConstants.JSON_BIO);
        Assert.isTrue(StringUtils.hasText(uid), ErrorMessages.OAUTH_USER_ID_MISSING);
        return new OauthUserRecord(uid, username, avatarUrl, bio);
    }

    protected abstract String userBody(String accessToken);

    protected String redirectUri() {
        String base = oauthConfig.getCallbackBaseUrl();
        Assert.hasText(base, ErrorMessages.OAUTH_CALLBACK_BASE_MISSING);
        if (base.endsWith(HttpConstants.SLASH)) {
            base = base.substring(0, base.length() - 1);
        }
        return base + ApiPaths.OAUTH_CALLBACK_PATH_PREFIX + channel().pathValue() + ApiPaths.OAUTH_CALLBACK_SUFFIX;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return null;
    }

    private static String text(JsonNode node, String field) {
        JsonNode child = node.get(field);
        return child == null || child.isNull() ? null : child.asText();
    }

    protected String signState(String payload, String secret) throws NoSuchAlgorithmException, InvalidKeyException {
        return payload + OauthConstants.STATE_SIGNATURE_SEPARATOR + hmac(payload, secret);
    }

    protected String hmac(String payload, String secret) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance(CryptoConstants.HMAC_SHA256);
        SecretKeySpec secretKey =
                new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), CryptoConstants.HMAC_SHA256);
        mac.init(secretKey);
        byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(raw);
    }
}
