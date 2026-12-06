package com.flydeer.controller.aop;

import com.flydeer.controller.enums.AuthRequiredLevel;
import com.flydeer.controller.enums.AuthResolveLevel;
import com.flydeer.contract.common.request.ApiRequest;
import org.springframework.web.bind.annotation.RequestBody;

import java.lang.annotation.*;

/**
 * Marks an {@link ApiRequest} (or subclass) parameter to be resolved from HTTP auth context.
 * Can be combined with {@link RequestBody}: body is deserialized first, then auth fields are filled.
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuthCheck {

    /**
     * How much auth context to resolve into the request.
     */
    AuthResolveLevel resolve() default AuthResolveLevel.NONE;

    /**
     * Minimum auth level required to enter the endpoint.
     */
    AuthRequiredLevel required() default AuthRequiredLevel.ANONYMOUS;
}
