package com.lookup.server.adapter.in.web.terms;

import com.lookup.server.domain.terms.DuplicateTermsVersionException;
import com.lookup.server.domain.terms.TermsNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 전역 핸들러의 Exception 처리보다 먼저 매칭되도록 최우선 순위를 둔다. */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = TermsController.class)
class TermsExceptionHandler {

  @ExceptionHandler(DuplicateTermsVersionException.class)
  ResponseEntity<ProblemDetail> duplicateVersion(DuplicateTermsVersionException e) {
    ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
        "동시에 등록된 약관이 있습니다. 다시 시도해 주세요.");
    body.setProperty("code", "TERMS_VERSION_CONFLICT");
    return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
  }

  @ExceptionHandler(TermsNotFoundException.class)
  ResponseEntity<ProblemDetail> notFound(TermsNotFoundException e) {
    ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
        "약관을 찾을 수 없습니다.");
    body.setProperty("code", "TERMS_NOT_FOUND");
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
  }
}
