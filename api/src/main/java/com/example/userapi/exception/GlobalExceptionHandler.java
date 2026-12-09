package com.example.userapi.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body, HttpHeaders headers,
                                                             HttpStatusCode status, WebRequest request) {
        String message = HttpStatus.valueOf(status.value()).getReasonPhrase();
        if (exception instanceof MethodArgumentNotValidException invalid) {
            message = invalid.getBindingResult().getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .distinct()
                    .collect(Collectors.joining("; "));
        } else if (exception instanceof HttpMessageNotReadableException) {
            message = "Malformed or missing JSON body";
        } else if (exception instanceof TypeMismatchException) {
            message = "Invalid request parameter or path variable";
        } else if (exception instanceof ErrorResponse error && error.getBody().getDetail() != null) {
            message = error.getBody().getDetail();
        }

        String path = ((ServletWebRequest) request).getRequest().getRequestURI();
        return super.handleExceptionInternal(exception, error(status, message, path), headers, status, request);
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ApiError> invalidSort(HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "Invalid sort property", request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> integrityConflict(HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "The change conflicts with existing data", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception exception, HttpServletRequest request) {
        logger.error("Request failed", exception);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request);
    }

    private ResponseEntity<ApiError> response(HttpStatus status, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(error(status, message, request.getRequestURI()));
    }

    private ApiError error(HttpStatusCode status, String message, String path) {
        return new ApiError(Instant.now(), status.value(), HttpStatus.valueOf(status.value()).getReasonPhrase(),
                message, path);
    }

    record ApiError(Instant timestamp, int status, String error, String message, String path) {
    }
}
