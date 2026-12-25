package com.flydeer.common.exception;

import lombok.Getter;

/**
 * Root checked exception for the API error passing chain.
 *
 * <p>{@code httpStatus} is stored as an int so {@code flydeer-common} stays free of Spring Web.
 */
@Getter
public abstract class AppException extends Exception {

    private final int code;
    private final int httpStatus;

    protected AppException(int code, int httpStatus, String message) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }
}
