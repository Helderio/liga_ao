package com.helderio.ligaao.common;

import com.helderio.ligaao.monitoring.ErrorLogService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private final ErrorLogService errorLogService;

  public GlobalExceptionHandler(ErrorLogService errorLogService) {
    this.errorLogService = errorLogService;
  }

  @ExceptionHandler(ApiException.class)
  ResponseEntity<ApiError> handleApiException(ApiException exception, HttpServletRequest request) {
    logSafely(exception, request);
    var error = new ApiError(Instant.now(), exception.status().value(), exception.code(), exception.getMessage(), Map.of());
    return ResponseEntity.status(exception.status()).body(error);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception, HttpServletRequest request) {
    logSafely(exception, request);
    Map<String, String> fields = new HashMap<>();
    for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
      fields.put(fieldError.getField(), fieldError.getDefaultMessage());
    }
    var error = new ApiError(Instant.now(), 400, "validation_failed", "Dados inválidos.", fields);
    return ResponseEntity.badRequest().body(error);
  }

  @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
  ResponseEntity<ApiError> handleBadRequest(Exception exception, HttpServletRequest request) {
    logSafely(exception, request);
    var error = new ApiError(Instant.now(), 400, "invalid_request", "Pedido inválido.", Map.of());
    return ResponseEntity.badRequest().body(error);
  }

  @ExceptionHandler(AccessDeniedException.class)
  ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException exception, HttpServletRequest request) {
    var error = new ApiError(Instant.now(), 403, "forbidden", "Acesso negado.", Map.of());
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  ResponseEntity<ApiError> handleMethodNotAllowed(HttpRequestMethodNotSupportedException exception, HttpServletRequest request) {
    var error = new ApiError(Instant.now(), 405, "method_not_allowed", "Método não permitido.", Map.of());
    return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(error);
  }

  @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
  ResponseEntity<ApiError> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException exception, HttpServletRequest request) {
    var error = new ApiError(Instant.now(), 415, "unsupported_media_type", "Tipo de conteúdo não suportado.", Map.of());
    return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(error);
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<ApiError> handleUnexpected(Exception exception, HttpServletRequest request) {
    logSafely(exception, request);
    var error = new ApiError(Instant.now(), 500, "internal_error", "Erro interno.", Map.of());
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
  }

  private void logSafely(Exception exception, HttpServletRequest request) {
    try {
      errorLogService.log(exception, request);
    } catch (RuntimeException ignored) {
      // Error logging must never hide the original API response.
    }
  }
}
