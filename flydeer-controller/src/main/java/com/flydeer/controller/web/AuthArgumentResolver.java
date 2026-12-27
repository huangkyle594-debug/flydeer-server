package com.flydeer.controller.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.constants.JsonFields;
import com.flydeer.common.exception.auth.AccessTokenParseException;
import com.flydeer.common.exception.auth.NeedAdminException;
import com.flydeer.common.exception.auth.NeedLoginException;
import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.business.UserInvalidException;
import com.flydeer.contract.common.request.ApiRequest;
import com.flydeer.contract.user.AuthContextApi;
import com.flydeer.contract.user.AuthTokenApi;
import com.flydeer.contract.user.vo.AccessTokenContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.DataBinder;
import org.springframework.validation.SmartValidator;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestDataBinder;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Resolves {@link ApiRequest} (and subclasses) annotated with {@link AuthCheck}.
 * JSON body is used when {@link RequestBody} is present; otherwise query parameters are bound.
 */
@Component
public class AuthArgumentResolver implements HandlerMethodArgumentResolver {

    private final AuthTokenApi authTokenApi;
    private final AuthContextApi authContextApi;
    private final AuthCookieSupport authCookieSupport;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    public AuthArgumentResolver(
            AuthTokenApi authTokenApi,
            AuthContextApi authContextApi,
            AuthCookieSupport authCookieSupport,
            ObjectMapper objectMapper,
            Validator validator) {
        this.authTokenApi = authTokenApi;
        this.authContextApi = authContextApi;
        this.authCookieSupport = authCookieSupport;
        this.objectMapper = objectMapper;
        this.validator = validator;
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
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory)
            throws Exception {

        AuthCheck authCheck = parameter.getParameterAnnotation(AuthCheck.class);
        if (authCheck == null) {
            throw new IllegalStateException(ErrorMessages.AUTH_CHECK_REQUIRED);
        }

        ApiRequest apiRequest = resolveInput(parameter, webRequest, binderFactory);
        HttpServletRequest httpRequest = webRequest.getNativeRequest(HttpServletRequest.class);
        AccessTokenContext claims = resolveClaims(authCheck.resolve(), httpRequest);
        enforceRequired(authCheck.required(), claims);
        clearAuthFields(apiRequest);
        if (claims != null) {
            fillRequest(apiRequest, claims, authCheck.resolve());
        }
        validateIfNeeded(parameter, apiRequest);
        return apiRequest;
    }

    private void validateIfNeeded(MethodParameter parameter, ApiRequest apiRequest)
            throws MethodArgumentNotValidException {
        if (!parameter.hasParameterAnnotation(Valid.class) && !parameter.hasParameterAnnotation(Validated.class)) {
            return;
        }
        String objectName = parameter.getParameterName() == null ? JsonFields.REQUEST : parameter.getParameterName();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(apiRequest, objectName);
        if (validator instanceof SmartValidator smartValidator) {
            smartValidator.validate(apiRequest, errors, validationHints(parameter));
        } else {
            validator.validate(apiRequest).forEach(violation -> {
                String field = violation.getPropertyPath().toString();
                String code = violation
                        .getConstraintDescriptor()
                        .getAnnotation()
                        .annotationType()
                        .getSimpleName();
                if (field.isEmpty()) {
                    errors.reject(code, violation.getMessage());
                } else {
                    errors.rejectValue(field, code, violation.getMessage());
                }
            });
        }
        if (errors.hasErrors()) {
            throw new MethodArgumentNotValidException(parameter, errors);
        }
    }

    private static Object[] validationHints(MethodParameter parameter) {
        Validated validated = parameter.getParameterAnnotation(Validated.class);
        return validated == null ? new Object[0] : validated.value();
    }

    private ApiRequest resolveInput(
            MethodParameter parameter, NativeWebRequest webRequest, WebDataBinderFactory binderFactory)
            throws Exception {
        if (parameter.getParameterAnnotation(RequestBody.class) != null) {
            return resolveBody(parameter, webRequest);
        }
        ApiRequest apiRequest = createEmpty(parameter.getParameterType());
        HttpServletRequest httpRequest = webRequest.getNativeRequest(HttpServletRequest.class);
        if (httpRequest != null && binderFactory != null) {
            DataBinder binder = binderFactory.createBinder(webRequest, apiRequest, JsonFields.REQUEST);
            if (binder instanceof ServletRequestDataBinder servletBinder) {
                servletBinder.bind(httpRequest);
            }
        }
        return apiRequest;
    }

    private ApiRequest resolveBody(MethodParameter parameter, NativeWebRequest webRequest) {
        RequestBody requestBody = parameter.getParameterAnnotation(RequestBody.class);
        HttpServletRequest httpRequest = webRequest.getNativeRequest(HttpServletRequest.class);
        if (httpRequest == null) {
            if (requestBody != null && requestBody.required()) {
                throw missingBody(parameter);
            }
            return createEmpty(parameter.getParameterType());
        }

        byte[] bodyBytes;
        try {
            bodyBytes = StreamUtils.copyToByteArray(httpRequest.getInputStream());
        } catch (IOException ex) {
            throw new HttpMessageNotReadableException(
                    ErrorMessages.FAILED_TO_READ_BODY, ex, new ServletServerHttpRequest(httpRequest));
        }

        if (bodyBytes.length == 0) {
            if (requestBody != null && requestBody.required()) {
                throw missingBody(parameter, new ServletServerHttpRequest(httpRequest));
            }
            return createEmpty(parameter.getParameterType());
        }

        ServletServerHttpRequest inputMessage = new ServletServerHttpRequest(httpRequest);
        try {
            JavaType javaType = objectMapper.constructType(parameter.getGenericParameterType());
            ApiRequest parsed = objectMapper.readValue(bodyBytes, javaType);
            if (parsed == null) {
                if (requestBody != null && requestBody.required()) {
                    throw missingBody(parameter, inputMessage);
                }
                return createEmpty(parameter.getParameterType());
            }
            return parsed;
        } catch (JsonProcessingException ex) {
            throw new HttpMessageNotReadableException(
                    ErrorMessages.JSON_PARSE_ERROR_PREFIX + ex.getOriginalMessage(), ex, inputMessage);
        } catch (IOException ex) {
            throw new HttpMessageNotReadableException(ErrorMessages.FAILED_TO_READ_BODY, ex, inputMessage);
        }
    }

    private static HttpMessageNotReadableException missingBody(MethodParameter parameter) {
        return new HttpMessageNotReadableException(
                ErrorMessages.MISSING_BODY_PREFIX + parameter.getParameterType().getSimpleName(),
                (HttpInputMessage) null);
    }

    private static HttpMessageNotReadableException missingBody(
            MethodParameter parameter, HttpInputMessage inputMessage) {
        return new HttpMessageNotReadableException(
                ErrorMessages.MISSING_BODY_PREFIX + parameter.getParameterType().getSimpleName(), inputMessage);
    }

    private ApiRequest createEmpty(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return (ApiRequest) constructor.newInstance();
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ErrorMessages.CANNOT_INSTANTIATE_PREFIX + type.getName(), ex);
        }
    }

    private void clearAuthFields(ApiRequest apiRequest) {
        apiRequest.setUserId(null);
        apiRequest.setVerified(false);
        apiRequest.setDisplayName(null);
        apiRequest.setAllUserIds(null);
    }

    private AccessTokenContext resolveClaims(AuthResolveLevel resolveLevel, HttpServletRequest httpRequest)
            throws AccessTokenParseException {
        if (resolveLevel == AuthResolveLevel.NONE || httpRequest == null) {
            return null;
        }
        String token = authCookieSupport.extractAccessToken(httpRequest);
        if (!StringUtils.hasText(token)) {
            return null;
        }
        return authTokenApi.parseAccessToken(token);
    }

    private void enforceRequired(AuthRequiredLevel required, AccessTokenContext claims)
            throws NeedLoginException, NeedVerifyException, NeedAdminException, UserInvalidException {

        if (required == AuthRequiredLevel.ANONYMOUS) {
            return;
        }
        if (claims == null) {
            throw new NeedLoginException();
        }
        if (!claims.active()) {
            throw new UserInvalidException();
        }
        if (required == AuthRequiredLevel.VERIFIED && !claims.isVerified()) {
            throw new NeedVerifyException();
        }
        if (required == AuthRequiredLevel.ADMIN && !authContextApi.isAdmin(claims.getUserId())) {
            throw new NeedAdminException();
        }
    }

    private void fillRequest(ApiRequest apiRequest, AccessTokenContext claims, AuthResolveLevel resolveLevel) {
        apiRequest.setUserId(claims.getUserId());
        apiRequest.setVerified(claims.isVerified());
        apiRequest.setDisplayName(claims.getName());

        if (resolveLevel == AuthResolveLevel.SELF) {
            apiRequest.setAllUserIds(List.of(claims.getUserId()));
            return;
        }
        if (resolveLevel == AuthResolveLevel.DELEGATE) {
            List<Long> delegatedIds = authContextApi.listAcceptedDelegatedIds(claims.getUserId());
            List<Long> allUserIds = new ArrayList<>(delegatedIds.size() + 1);
            allUserIds.add(claims.getUserId());
            allUserIds.addAll(delegatedIds);
            apiRequest.setAllUserIds(allUserIds);
        }
    }
}
