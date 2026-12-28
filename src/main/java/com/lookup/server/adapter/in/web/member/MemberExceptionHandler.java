package com.lookup.server.adapter.in.web.member;

import com.lookup.server.domain.member.DuplicateMemberException;
import com.lookup.server.domain.member.InvalidProfileImageException;
import com.lookup.server.domain.member.InvalidTermsException;
import com.lookup.server.domain.member.RequiredTermsNotAgreedException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 전역 핸들러의 Exception 처리보다 먼저 매칭되도록 최우선 순위를 둔다. */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = MemberController.class)
class MemberExceptionHandler {

  @ExceptionHandler(DuplicateMemberException.class)
  ResponseEntity<ProblemDetail> duplicate(DuplicateMemberException e) {
    return switch (e.field()) {
      case LOGIN_ID -> build(HttpStatus.CONFLICT, "LOGIN_ID_DUPLICATED", "이미 사용 중인 아이디입니다.");
      case EMAIL -> build(HttpStatus.CONFLICT, "EMAIL_DUPLICATED", "이미 사용 중인 이메일입니다.");
      case NICKNAME -> build(HttpStatus.CONFLICT, "NICKNAME_DUPLICATED", "이미 사용 중인 닉네임입니다.");
      case UNSPECIFIED -> build(HttpStatus.CONFLICT, "MEMBER_DUPLICATED",
          "이미 사용 중인 정보가 있습니다. 다시 시도해 주세요.");
    };
  }

  @ExceptionHandler(RequiredTermsNotAgreedException.class)
  ResponseEntity<ProblemDetail> requiredTermsNotAgreed(RequiredTermsNotAgreedException e) {
    return build(HttpStatus.BAD_REQUEST, "REQUIRED_TERMS_NOT_AGREED", "필수 약관에 모두 동의해 주세요.");
  }

  @ExceptionHandler(InvalidTermsException.class)
  ResponseEntity<ProblemDetail> invalidTerms(InvalidTermsException e) {
    return build(HttpStatus.BAD_REQUEST, "INVALID_TERMS", "유효하지 않은 약관이 포함되어 있습니다.");
  }

  @ExceptionHandler(InvalidProfileImageException.class)
  ResponseEntity<ProblemDetail> invalidProfileImage(InvalidProfileImageException e) {
    return build(HttpStatus.BAD_REQUEST, "INVALID_PROFILE_IMAGE",
        "프로필 사진은 가로와 세로가 4096px 이하인 JPEG 또는 PNG여야 합니다.");
  }

  private ResponseEntity<ProblemDetail> build(HttpStatus status, String code, String message) {
    ProblemDetail body = ProblemDetail.forStatusAndDetail(status, message);
    body.setProperty("code", code);
    return ResponseEntity.status(status).body(body);
  }
}
