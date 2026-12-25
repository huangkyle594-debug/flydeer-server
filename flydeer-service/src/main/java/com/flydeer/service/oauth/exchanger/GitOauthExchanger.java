package com.flydeer.service.oauth.exchanger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flydeer.service.oauth.config.GitOauthConfig;
import com.flydeer.service.oauth.config.OauthConfig;
import com.flydeer.service.oauth.model.OauthUserRecord;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.AllArgsConstructor;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@AllArgsConstructor
public abstract class GitOauthExchanger implements OauthExchanger {

    private OauthConfig oauthConfig;
    protected RestClient restClient;
    protected ObjectMapper mapper;

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    @Override
    public String buildAuthorizeUrl() throws NoSuchAlgorithmException, InvalidKeyException {
        String state = signState("GITHUB:" + System.currentTimeMillis(), oauthConfig.getSecret());
        StringBuilder sb = new StringBuilder();
        sb.append(getGitOauthConfig().getAuthorizeUrl())
                .append("?client_id=")
                .append(enc(getGitOauthConfig().getClientId()))
                .append("&redirect_uri=")
                .append(enc(getGitOauthConfig().getRedirectUri()))
                .append("&response_type=code")
                .append("&state=")
                .append(enc(state));
        if (StringUtils.hasText(getGitOauthConfig().getScope())) {
            sb.append("&scope=").append(enc(getGitOauthConfig().getScope()));
        }
        return sb.toString();
    }

    protected abstract GitOauthConfig getGitOauthConfig();

    @Override
    public void validateState(String state) throws NoSuchAlgorithmException, InvalidKeyException {
        String[] parts = state.split("\\.", 2);
        String payload = parts[0];
        String signature = parts[1];
        Assert.isTrue(hmac(payload, oauthConfig.getSecret()).equals(signature), "invalid oauth state signature");
        String[] payloadParts = payload.split(":", 2);
        Assert.isTrue(payloadParts.length == 2, "invalid oauth state payload");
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

    protected abstract String tokenBody(String code);

    public OauthUserRecord fetchUser(String accessToken) throws JsonProcessingException {
        String body = userBody(accessToken);
        JsonNode node = mapper.readTree(body);
        String uid = firstNonBlank(text(node, "id"), text(node, "login"));
        String username = firstNonBlank(text(node, "name"), text(node, "login"), "user");
        Assert.isTrue(StringUtils.hasText(uid), "oauth user id missing");
        return new OauthUserRecord(uid, username);
    }

    protected abstract String userBody(String accessToken);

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

    protected String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
