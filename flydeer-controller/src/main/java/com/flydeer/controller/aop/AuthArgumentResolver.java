package com.flydeer.controller.aop;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flydeer.common.exception.auth.AccessTokenParseException;
import com.flydeer.common.exception.auth.NeedAdminException;
import com.flydeer.common.exception.auth.NeedLoginException;
import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.business.UserInvalidException;
import com.flydeer.contract.common.request.ApiRequest;
import com.flydeer.contract.user.enums.DelegateRelationEnum;
import com.flydeer.contract.user.enums.DelegateStatusEnum;
import com.flydeer.controller.enums.AuthRequiredLevel;
import com.flydeer.controller.enums.AuthResolveLevel;
import com.flydeer.controller.utils.AuthCookieUtils;
import com.flydeer.repository.mysql.dto.UserDelegateDTO;
import com.flydeer.service.oauth.JwtTokenService;
import com.flydeer.service.oauth.model.AccessTokenClaims;
import com.flydeer.service.user.UserDelegateService;
import com.flydeer.service.user.config.UserConfig;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Resolves {@link ApiRequest} (and subclasses) annotated with {@link AuthCheck}.
 * When {@link RequestBody} is also present, deserializes the HTTP body first, then fills auth fields.
 */
@Component
public class AuthArgumentResolver implements HandlerMethodArgumentResolver {

    private final JwtTokenService jwtTokenService;
    private final UserDelegateService userDelegateService;
    private final AuthCookieUtils authCookieUtils;
    private final UserConfig userConfig;
    private final ObjectMapper objectMapper;

    public AuthArgumentResolver(
            JwtTokenService jwtTokenService,
            UserDelegateService userDelegateService,
            AuthCookieUtils authCookieUtils,
            UserConfig userConfig,
            ObjectMapper objectMapper) {
        this.jwtTokenService = jwtTokenService;
        this.userDelegateService = userDelegateService;
        this.authCookieUtils = authCookieUtils;
        this.userConfig = userConfig;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(AuthCheck.class)
                && ApiRequest.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            @NonNull NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory)
            throws AccessTokenParseException, NeedLoginException, NeedVerifyException, NeedAdminException,
                    UserInvalidException {

        AuthCheck authCheck = parameter.getParameterAnnotation(AuthCheck.class);
        if (authCheck == null) {
            throw new IllegalStateException("@AuthCheck required");
        }

        ApiRequest apiRequest = resolveBody(parameter, webRequest);
        HttpServletRequest httpRequest = webRequest.getNativeRequest(HttpServletRequest.class);
        AccessTokenClaims claims = resolveClaims(authCheck.resolve(), httpRequest);
        enforceRequired(authCheck.required(), claims);
        // Always overwrite client-supplied auth fields.
        clearAuthFields(apiRequest);
        if (claims != null) {
            fillRequest(apiRequest, claims, authCheck.resolve());
        }
        return apiRequest;
    }

    private ApiRequest resolveBody(MethodParameter parameter, NativeWebRequest webRequest) {
        RequestBody requestBody = parameter.getParameterAnnotation(RequestBody.class);
        if (requestBody == null) {
            return createEmpty(parameter.getParameterType());
        }

        HttpServletRequest httpRequest = webRequest.getNativeRequest(HttpServletRequest.class);
        if (httpRequest == null) {
            if (requestBody.required()) {
                throw missingBody(parameter);
            }
            return createEmpty(parameter.getParameterType());
        }

        byte[] bodyBytes;
        try {
            bodyBytes = StreamUtils.copyToByteArray(httpRequest.getInputStream());
        } catch (IOException ex) {
            throw new HttpMessageNotReadableException(
                    "Failed to read request body", ex, new ServletServerHttpRequest(httpRequest));
        }

        if (bodyBytes.length == 0) {
            if (requestBody.required()) {
                throw missingBody(parameter, new ServletServerHttpRequest(httpRequest));
            }
            return createEmpty(parameter.getParameterType());
        }

        ServletServerHttpRequest inputMessage = new ServletServerHttpRequest(httpRequest);
        try {
            JavaType javaType = objectMapper.constructType(parameter.getGenericParameterType());
            ApiRequest parsed = objectMapper.readValue(bodyBytes, javaType);
            if (parsed == null) {
                if (requestBody.required()) {
                    throw missingBody(parameter, inputMessage);
                }
                return createEmpty(parameter.getParameterType());
            }
            return parsed;
        } catch (JsonProcessingException ex) {
            throw new HttpMessageNotReadableException("JSON parse error: " + ex.getOriginalMessage(), ex, inputMessage);
        } catch (IOException ex) {
            throw new HttpMessageNotReadableException("Failed to read request body", ex, inputMessage);
        }
    }

    private static HttpMessageNotReadableException missingBody(MethodParameter parameter) {
        return new HttpMessageNotReadableException(
                "Required request body is missing: "
                        + parameter.getParameterType().getSimpleName(),
                (HttpInputMessage) null);
    }

    private static HttpMessageNotReadableException missingBody(
            MethodParameter parameter, HttpInputMessage inputMessage) {
        return new HttpMessageNotReadableException(
                "Required request body is missing: "
                        + parameter.getParameterType().getSimpleName(),
                inputMessage);
    }

    private ApiRequest createEmpty(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return (ApiRequest) constructor.newInstance();
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot instantiate " + type.getName(), ex);
        }
    }

    private void clearAuthFields(ApiRequest apiRequest) {
        apiRequest.setUserId(null);
        apiRequest.setVerified(false);
        apiRequest.setName(null);
        apiRequest.setAllUserIds(null);
    }

    private AccessTokenClaims resolveClaims(AuthResolveLevel resolveLevel, HttpServletRequest httpRequest)
            throws AccessTokenParseException {
        if (resolveLevel == AuthResolveLevel.NONE || httpRequest == null) {
            return null;
        }
        String token = authCookieUtils.extractAccessToken(httpRequest);
        if (!StringUtils.hasText(token)) {
            return null;
        }
        return jwtTokenService.parseAccessToken(token);
    }

    private void enforceRequired(AuthRequiredLevel required, AccessTokenClaims claims)
            throws NeedLoginException, NeedVerifyException, NeedAdminException, UserInvalidException {

        if (required == AuthRequiredLevel.ANONYMOUS) {
            return;
        }
        if (claims == null) {
            throw new NeedLoginException();
        }
        // status comes from JWT; disable takes effect after access token expires / refresh.
        if (!claims.active()) {
            throw new UserInvalidException();
        }
        if (required == AuthRequiredLevel.VERIFIED && !claims.isVerified()) {
            throw new NeedVerifyException();
        }
        if (required == AuthRequiredLevel.ADMIN && !userConfig.isAdmin(claims.getUserId())) {
            throw new NeedAdminException();
        }
    }

    private void fillRequest(ApiRequest apiRequest, AccessTokenClaims claims, AuthResolveLevel resolveLevel) {
        apiRequest.setUserId(claims.getUserId());
        apiRequest.setVerified(claims.isVerified());
        apiRequest.setName(claims.getName());

        if (resolveLevel == AuthResolveLevel.SELF) {
            apiRequest.setAllUserIds(List.of(claims.getUserId()));
            return;
        }
        if (resolveLevel == AuthResolveLevel.DELEGATE) {
            List<Long> delegatedIds = userDelegateService
                    .queryDelegations(
                            claims.getUserId(),
                            List.of(DelegateStatusEnum.ACCEPTED.name()),
                            DelegateRelationEnum.DELEGATOR)
                    .stream()
                    .map(UserDelegateDTO::getDelegatedId)
                    .toList();
            List<Long> allUserIds = new ArrayList<>(delegatedIds.size() + 1);
            allUserIds.add(claims.getUserId());
            allUserIds.addAll(delegatedIds);
            apiRequest.setAllUserIds(allUserIds);
        }
    }
}
