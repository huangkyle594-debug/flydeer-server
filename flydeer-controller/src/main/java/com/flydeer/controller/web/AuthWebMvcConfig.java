package com.flydeer.controller.web;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;

/**
 * Registers {@link AuthArgumentResolver} and moves it ahead of {@code @RequestBody} handling.
 * Built-in body resolvers run first and would otherwise bind JSON without login context.
 */
@Component
public class AuthWebMvcConfig implements WebMvcConfigurer, BeanPostProcessor {

    private final ObjectProvider<AuthArgumentResolver> authArgumentResolver;

    public AuthWebMvcConfig(ObjectProvider<AuthArgumentResolver> authArgumentResolver) {
        this.authArgumentResolver = authArgumentResolver;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(authArgumentResolver.getObject());
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (bean instanceof RequestMappingHandlerAdapter adapter) {
            AuthArgumentResolver resolver = authArgumentResolver.getIfAvailable();
            if (resolver != null) {
                adapter.setArgumentResolvers(prioritize(resolver, adapter.getArgumentResolvers()));
            }
        }
        return bean;
    }

    static List<HandlerMethodArgumentResolver> prioritize(
            AuthArgumentResolver authResolver, List<HandlerMethodArgumentResolver> existing) {
        List<HandlerMethodArgumentResolver> resolvers = new ArrayList<>();
        resolvers.add(authResolver);
        if (existing == null) {
            return resolvers;
        }
        for (HandlerMethodArgumentResolver resolver : existing) {
            if (!(resolver instanceof AuthArgumentResolver)) {
                resolvers.add(resolver);
            }
        }
        return resolvers;
    }
}
