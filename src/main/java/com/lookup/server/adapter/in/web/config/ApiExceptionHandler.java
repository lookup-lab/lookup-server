package com.lookup.server.adapter.in.web.config;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

/** 스택트레이스/SQL/입력값을 응답과 로그에 노출하지 않는다. 도메인별 예외는 각 도메인 어댑터에서 처리한다. */
@Slf4j
@RestControllerAdvice
class ApiExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ProblemDetail> validation(MethodArgumentNotValidException e) {
    List<String> fields = e.getBindingResult().getFieldErrors().stream()
        .map(FieldError::getField).distinct().toList();
    return build(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "입력값이 올바르지 않습니다.", fields);
  }

  @ExceptionHandler({HttpMessageNotReadableException.class, HttpMediaTypeNotSupportedException.class,
      MethodArgumentTypeMismatchException.class, HandlerMethodValidationException.class,
      MissingServletRequestParameterException.class, MissingServletRequestPartException.class,
      MultipartException.class})
  ResponseEntity<ProblemDetail> unreadable(Exception e) {
    return build(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "입력값이 올바르지 않습니다.", List.of());
  }

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  ResponseEntity<ProblemDetail> uploadTooLarge(MaxUploadSizeExceededException e) {
    return build(HttpStatus.CONTENT_TOO_LARGE, "FILE_TOO_LARGE", "파일 크기가 너무 큽니다.", List.of());
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<ProblemDetail> unexpected(Exception e) {
    log.error("Unhandled exception type={}", e.getClass().getName());
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "일시적인 오류가 발생했습니다.", List.of());
  }

  private ResponseEntity<ProblemDetail> build(HttpStatus status, String code, String message,
      List<String> fields) {
    ProblemDetail body = ProblemDetail.forStatusAndDetail(status, message);
    body.setProperty("code", code);
    if (!fields.isEmpty()) {
      body.setProperty("fields", fields);
    }
    return ResponseEntity.status(status).body(body);
  }
}
