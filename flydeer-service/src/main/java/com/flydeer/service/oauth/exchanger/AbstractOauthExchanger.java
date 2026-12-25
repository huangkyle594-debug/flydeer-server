package com.flydeer.service.oauth.exchanger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String CALLBACK_PATH_PREFIX = "/api/v1/auth/oauth/";

    private OauthConfig oauthConfig;
    protected RestClient restClient;
    protected ObjectMapper mapper;

    @Override
    public String buildAuthorizeUrl() throws NoSuchAlgorithmException, InvalidKeyException {
        OauthProviderConfig config = getOauthProviderConfig();
        String state = signState(channel().name() + ":" + System.currentTimeMillis(), oauthConfig.getSecret());
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(config.getAuthorizeUrl())
                .queryParam("client_id", config.getClientId())
                .queryParam("redirect_uri", redirectUri())
                .queryParam("response_type", "code")
                .queryParam("state", state);
        if (StringUtils.hasText(config.getScope())) {
            builder.queryParam("scope", config.getScope());
        }
        return builder.encode().build().toUriString();
    }

    @Override
    public void validateState(String state) throws NoSuchAlgorithmException, InvalidKeyException {
        Assert.hasText(state, "oauth state missing");
        String[] parts = state.split("\\.", 2);
        Assert.isTrue(parts.length == 2, "invalid oauth state");
        String payload = parts[0];
        String signature = parts[1];
        byte[] expected = hmac(payload, oauthConfig.getSecret()).getBytes(StandardCharsets.UTF_8);
        byte[] actual = signature.getBytes(StandardCharsets.UTF_8);
        Assert.isTrue(MessageDigest.isEqual(expected, actual), "invalid oauth state signature");
        String[] payloadParts = payload.split(":", 2);
        Assert.isTrue(payloadParts.length == 2, "invalid oauth state payload");
        Assert.isTrue(channel().name().equals(payloadParts[0]), "oauth state channel mismatch");
        long ts = Long.parseLong(payloadParts[1]);
        Assert.isTrue(System.currentTimeMillis() - ts <= oauthConfig.getTimeout(), "oauth state expired");
    }

    @Override
    public OauthUserRecord exchange(String code) throws JsonProcessingException {
        String accessToken = fetchAccessToken(code);
        return fetchUser(accessToken);
    }

    public String fetchAccessToken(String code) throws JsonProcessingException {
        String body = tokenBody(code);
        JsonNode node = mapper.readTree(body);
        String token = text(node, "access_token");
        Assert.isTrue(StringUtils.hasText(token), "oauth token missing");
        return token;
    }

    protected abstract OauthProviderConfig getOauthProviderConfig();

    protected abstract String tokenBody(String code);

    public OauthUserRecord fetchUser(String accessToken) throws JsonProcessingException {
        String body = userBody(accessToken);
        JsonNode node = mapper.readTree(body);
        String uid = firstNonBlank(text(node, "id"), text(node, "login"));
        String username = firstNonBlank(text(node, "name"), text(node, "login"), "user");
        String avatarUrl = firstNonBlank(text(node, "avatar_url"), text(node, "avatar"));
        String bio = text(node, "bio");
        Assert.isTrue(StringUtils.hasText(uid), "oauth user id missing");
        return new OauthUserRecord(uid, username, avatarUrl, bio);
    }

    protected abstract String userBody(String accessToken);

    protected String redirectUri() {
        String base = oauthConfig.getCallbackBaseUrl();
        Assert.hasText(base, "oauth callback base url missing");
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + CALLBACK_PATH_PREFIX + channel().pathValue() + "/callback";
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
        return payload + "." + hmac(payload, secret);
    }

    protected String hmac(String payload, String secret) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
        mac.init(secretKey);
        byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(raw);
    }
}
