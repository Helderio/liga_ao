package com.helderio.ligaao.common;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import com.helderio.ligaao.monitoring.ErrorLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
