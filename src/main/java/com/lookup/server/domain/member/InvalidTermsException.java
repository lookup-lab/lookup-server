package com.lookup.server.domain.member;

/** 없거나 비활성화된 약관에 동의하려 할 때 발생한다. */
public class InvalidTermsException extends RuntimeException {

  public InvalidTermsException() {
    super("Agreed terms are not active");
  }
}
