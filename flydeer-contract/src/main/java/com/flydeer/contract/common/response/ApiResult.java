package com.flydeer.contract.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.flydeer.common.constants.JwtConstants;
import com.flydeer.common.exception.ErrorCodes;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Uniform API envelope used across modules.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResult<T> {

    private int code;

    private String message;

    private T data;

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(ErrorCodes.SUCCESS, JwtConstants.SUCCESS_MESSAGE, data);
    }

    public static ApiResult<Void> ok() {
        return new ApiResult<>(ErrorCodes.SUCCESS, JwtConstants.SUCCESS_MESSAGE, null);
    }

    public static ApiResult<Void> fail(int code, String message) {
        return new ApiResult<>(code, message, null);
    }

    public static <T> ApiResult<T> fail(int code, String message, T data) {
        return new ApiResult<>(code, message, data);
    }
}
