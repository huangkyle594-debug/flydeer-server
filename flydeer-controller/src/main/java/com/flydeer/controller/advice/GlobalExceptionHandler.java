package com.flydeer.controller.advice;

import com.flydeer.common.exception.AppException;
import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.request.GraphRevConflictException;
import com.flydeer.contract.common.response.ApiResult;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GraphRevConflictException.class)
    public ResponseEntity<ApiResult<Map<String, Integer>>> handleGraphRevConflict(GraphRevConflictException ex) {
        return ResponseEntity.status(ex.getHttpStatus())
                .body(ApiResult.fail(ex.getCode(), ex.getMessage(), Map.of("rev", ex.getRev())));
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResult<Void>> handleApp(AppException ex) {
        return ResponseEntity.status(ex.getHttpStatus()).body(ApiResult.fail(ex.getCode(), ex.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<ApiResult<List<Map<String, String>>>> handleValidation(Exception ex) {
        List<Map<String, String>> details = fieldErrors(ex).stream()
                .map(error -> Map.of(
                        "field",
                        error.getField(),
                        "message",
                        error.getDefaultMessage() == null ? "参数不合法" : error.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest().body(ApiResult.fail(ErrorCodes.VALIDATION_FAILED, "参数校验失败", details));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResult<Void>> handleMalformedBody(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(ApiResult.fail(ErrorCodes.MALFORMED_BODY, "请求体无法解析"));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResult<Void>> handleMissingParameter(MissingServletRequestParameterException ex) {
        return ResponseEntity.badRequest()
                .body(ApiResult.fail(ErrorCodes.MISSING_PARAMETER, "缺少必要参数: " + ex.getParameterName()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResult<Void>> handlePayloadTooLarge(MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(ApiResult.fail(ErrorCodes.PAYLOAD_TOO_LARGE, "请求体超出体积限制"));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResult<Void>> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(ApiResult.fail(ErrorCodes.UNSUPPORTED_MEDIA_TYPE, "不支持的 Content-Type"));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResult<Void>> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ApiResult.fail(ErrorCodes.METHOD_NOT_ALLOWED, "请求方法不被允许"));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResult<Void>> handleNoResource(NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResult.fail(ErrorCodes.NOT_FOUND, "接口不存在"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResult<Void>> handleOther(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.internalServerError().body(ApiResult.fail(ErrorCodes.UNKNOWN, "系统异常"));
    }

    private static List<FieldError> fieldErrors(Exception ex) {
        if (ex instanceof MethodArgumentNotValidException manv) {
            return manv.getBindingResult().getFieldErrors();
        }
        if (ex instanceof BindException bind) {
            return bind.getBindingResult().getFieldErrors();
        }
        return List.of();
    }
}
