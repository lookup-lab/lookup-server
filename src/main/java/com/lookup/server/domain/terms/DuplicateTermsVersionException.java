package com.lookup.server.domain.terms;

/** 같은 code의 같은 version이 이미 등록되어 있을 때(동시 등록 경합 포함) 발생한다. */
public class DuplicateTermsVersionException extends RuntimeException {

  public DuplicateTermsVersionException() {
    super("Terms version already exists");
  }

  public DuplicateTermsVersionException(Throwable cause) {
    super("Terms version already exists", cause);
  }
}
