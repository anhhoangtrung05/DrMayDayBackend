package com.example.drmayday.common.exception;

import com.example.drmayday.common.dto.BaseResponse;
import com.example.drmayday.common.dto.ErrorDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.sql.SQLException;
import java.util.UUID;

/**
 * Centralized exception handler that standardizes error responses across the system.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AppException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleAppException(AppException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        log.warn("AppException [code={}, key={}, detail={}]", errorCode.getCode(), errorCode.name(), ex.getMessage());
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(BaseResponse.error(errorCode, ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleValidationException(MethodArgumentNotValidException ex) {
        log.warn("Input validation failed: {}", ex.getMessage());
        FieldError fieldError = ex.getBindingResult().getFieldError();

        if (fieldError != null) {
            String defaultMessage = fieldError.getDefaultMessage();
            if ("INVALID_PHONE_NUMBER_FORMAT".equals(defaultMessage) || "2004".equals(defaultMessage)) {
                return ResponseEntity.status(ErrorCode.INVALID_PHONE_NUMBER_FORMAT.getHttpStatus())
                        .body(BaseResponse.error(ErrorCode.INVALID_PHONE_NUMBER_FORMAT));
            }
            if ("INVALID_PARAMETER_VALUE".equals(defaultMessage) || "2003".equals(defaultMessage)) {
                return ResponseEntity.status(ErrorCode.INVALID_PARAMETER_VALUE.getHttpStatus())
                        .body(BaseResponse.error(ErrorCode.INVALID_PARAMETER_VALUE));
            }
        }

        return ResponseEntity.status(ErrorCode.MISSING_REQUIRED_PARAMETER.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.MISSING_REQUIRED_PARAMETER));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        log.warn("Input parameter type mismatch: {}", ex.getMessage());
        return ResponseEntity.status(ErrorCode.INVALID_PARAMETER_TYPE.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.INVALID_PARAMETER_TYPE));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleMethodNotSupportedException(HttpRequestMethodNotSupportedException ex) {
        log.warn("HTTP method not supported: {}", ex.getMessage());
        return ResponseEntity.status(ErrorCode.METHOD_INVALID.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.METHOD_INVALID,
                        "Phương thức HTTP không được hỗ trợ: " + ex.getMethod()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("Access denied due to insufficient permissions: {}", ex.getMessage());
        return ResponseEntity.status(ErrorCode.ADMIN_ROLE_REQUIRED.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.ADMIN_ROLE_REQUIRED));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleAuthenticationException(AuthenticationException ex) {
        log.warn("Authentication failed: {}", ex.getMessage());
        return ResponseEntity.status(ErrorCode.TOKEN_INVALID.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.TOKEN_INVALID));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        log.warn("Failed to read request body: {}", ex.getMessage());
        tools.jackson.core.JacksonException jackson = findCause(ex, tools.jackson.core.JacksonException.class);
        if (jackson instanceof tools.jackson.databind.exc.UnrecognizedPropertyException) {
            return ResponseEntity.status(ErrorCode.INVALID_PARAMETER_VALUE.getHttpStatus())
                    .body(BaseResponse.error(ErrorCode.INVALID_PARAMETER_VALUE, describeUnreadableBody(ex)));
        }
        if (jackson instanceof tools.jackson.databind.exc.MismatchedInputException) {
            return ResponseEntity.status(ErrorCode.INVALID_PARAMETER_TYPE.getHttpStatus())
                    .body(BaseResponse.error(ErrorCode.INVALID_PARAMETER_TYPE, describeUnreadableBody(ex)));
        }
        return ResponseEntity.status(ErrorCode.INVALID_PARAMETER_VALUE.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.INVALID_PARAMETER_VALUE, describeUnreadableBody(ex)));
    }

    /**
     * Builds a specific message for an unreadable body: names the offending field when Jackson
     * reports one (e.g. "items[0].so_luong"), otherwise says whether the JSON is malformed or missing.
     */
    static String describeUnreadableBody(HttpMessageNotReadableException ex) {
        tools.jackson.core.JacksonException jackson = findCause(ex, tools.jackson.core.JacksonException.class);
        if (jackson == null) {
            return "Thiếu hoặc không đọc được nội dung request body";
        }
        if (jackson instanceof tools.jackson.core.exc.StreamReadException) {
            return "Nội dung request body không phải JSON hợp lệ";
        }
        String field = toFieldPath(jackson.getPath());
        if (field.isEmpty()) {
            return ErrorCode.INVALID_PARAMETER_VALUE.getMessage();
        }
        if (jackson instanceof tools.jackson.databind.exc.UnrecognizedPropertyException) {
            return "Trường không được hỗ trợ: " + field;
        }
        return "Giá trị của trường " + field + " không đúng kiểu dữ liệu";
    }

    private static <T extends Throwable> T findCause(Throwable ex, Class<T> type) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (type.isInstance(t)) {
                return type.cast(t);
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return null;
    }

    /** Joins Jackson's reference path into "a.b[0].c", using the JSON property names. */
    private static String toFieldPath(java.util.List<tools.jackson.core.JacksonException.Reference> path) {
        StringBuilder sb = new StringBuilder();
        for (tools.jackson.core.JacksonException.Reference ref : path) {
            if (ref.getPropertyName() != null) {
                if (!sb.isEmpty()) {
                    sb.append('.');
                }
                sb.append(ref.getPropertyName());
            } else if (ref.getIndex() >= 0) {
                sb.append('[').append(ref.getIndex()).append(']');
            }
        }
        return sb.toString();
    }

    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleDataAccessResourceFailureException(
            DataAccessResourceFailureException ex) {
        log.error("Database connection failure: {}", ex.getMessage(), ex);
        return ResponseEntity.status(ErrorCode.CANNOT_CONNECT_TO_DB.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.CANNOT_CONNECT_TO_DB));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        log.warn("Database integrity constraint violation: {}", ex.getMessage(), ex);
        String msg = ex.getMessage() != null ? ex.getMessage().toLowerCase() : "";
        if (msg.contains("duplicate key") || msg.contains("unique constraint") || msg.contains("violates unique") || msg.contains("uq_") || (msg.contains("unique") && msg.contains("constraint"))) {
            return ResponseEntity.status(ErrorCode.USER_PHONE_ALREADY_EXISTS.getHttpStatus())
                    .body(BaseResponse.error(ErrorCode.USER_PHONE_ALREADY_EXISTS));
        }
        return ResponseEntity.status(ErrorCode.INVALID_PARAMETER_VALUE.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.INVALID_PARAMETER_VALUE));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex) {
        log.warn("Max upload size exceeded: {}", ex.getMessage());
        return ResponseEntity.status(ErrorCode.FILE_SIZE_EXCEEDS_LIMIT.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.FILE_SIZE_EXCEEDS_LIMIT));
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleMissingServletRequestPartException(MissingServletRequestPartException ex) {
        log.warn("Missing request part: {}", ex.getMessage());
        if ("file".equalsIgnoreCase(ex.getRequestPartName())) {
            return ResponseEntity.status(ErrorCode.IMAGE_FILE_REQUIRED.getHttpStatus())
                    .body(BaseResponse.error(ErrorCode.IMAGE_FILE_REQUIRED));
        }
        return ResponseEntity.status(ErrorCode.MISSING_REQUIRED_PARAMETER.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.MISSING_REQUIRED_PARAMETER));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleMissingServletRequestParameterException(MissingServletRequestParameterException ex) {
        log.warn("Missing request parameter: {}", ex.getMessage());
        if ("file".equalsIgnoreCase(ex.getParameterName())) {
            return ResponseEntity.status(ErrorCode.IMAGE_FILE_REQUIRED.getHttpStatus())
                    .body(BaseResponse.error(ErrorCode.IMAGE_FILE_REQUIRED));
        }
        return ResponseEntity.status(ErrorCode.MISSING_REQUIRED_PARAMETER.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.MISSING_REQUIRED_PARAMETER));
    }

    @ExceptionHandler({DataAccessException.class, SQLException.class})
    public ResponseEntity<BaseResponse<ErrorDetail>> handleUnexpectedDatabaseException(Exception ex) {
        String traceId = newTraceId();
        log.error("Unexpected database/SQL exception [traceId={}]: ", traceId, ex);
        return ResponseEntity.status(ErrorCode.UNKNOWN_ERROR.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.UNKNOWN_ERROR,
                        "Lỗi xử lý dữ liệu không xác định (Mã tra cứu: " + traceId + ")"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse<ErrorDetail>> handleGeneralException(Exception ex) {
        String traceId = newTraceId();
        log.error("Unhandled system exception [traceId={}]: ", traceId, ex);
        return ResponseEntity.status(ErrorCode.UNKNOWN_ERROR.getHttpStatus())
                .body(BaseResponse.error(ErrorCode.UNKNOWN_ERROR,
                        ErrorCode.UNKNOWN_ERROR.getMessage() + " (Mã tra cứu: " + traceId + ")"));
    }

    private static String newTraceId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
