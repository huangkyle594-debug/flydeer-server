package com.flydeer.controller.web;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flydeer.common.config.JwtTokenConfig;
import com.flydeer.contract.user.AuthContextApi;
import jakarta.validation.Validation;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticApplicationContext;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.servlet.mvc.method.annotation.RequestResponseBodyMethodProcessor;

class AuthWebMvcConfigTest {

    @Test
    void authResolverRunsBeforeRequestBodyProcessor() {
        AuthArgumentResolver authResolver = new AuthArgumentResolver(
                token -> null,
                new AuthContextApi() {
                    @Override
                    public boolean isAdmin(Long userId) {
                        return false;
                    }

                    @Override
                    public List<Long> listAcceptedDelegatedIds(Long userId) {
                        return List.of();
                    }
                },
                new AuthCookieSupport(new JwtTokenConfig()),
                new ObjectMapper(),
                Validation.buildDefaultValidatorFactory().getValidator());

        StaticApplicationContext context = new StaticApplicationContext();
        context.refresh();
        RequestMappingHandlerAdapter adapter = new RequestMappingHandlerAdapter();
        adapter.setApplicationContext(context);
        adapter.setMessageConverters(List.of(new MappingJackson2HttpMessageConverter()));
        adapter.setCustomArgumentResolvers(List.of(authResolver));
        adapter.afterPropertiesSet();

        List<HandlerMethodArgumentResolver> defaults = adapter.getArgumentResolvers();
        int bodyIndex = indexOf(defaults, RequestResponseBodyMethodProcessor.class);
        int authIndex = indexOf(defaults, AuthArgumentResolver.class);
        assertTrue(bodyIndex >= 0 && authIndex > bodyIndex);

        List<HandlerMethodArgumentResolver> ordered = AuthWebMvcConfig.prioritize(authResolver, defaults);
        assertSame(authResolver, ordered.getFirst());
        assertInstanceOf(
                RequestResponseBodyMethodProcessor.class,
                ordered.get(indexOf(ordered, RequestResponseBodyMethodProcessor.class)));
    }

    private static int indexOf(List<HandlerMethodArgumentResolver> resolvers, Class<?> type) {
        for (int i = 0; i < resolvers.size(); i++) {
            if (type.isInstance(resolvers.get(i))) {
                return i;
            }
        }
        return -1;
    }
}
