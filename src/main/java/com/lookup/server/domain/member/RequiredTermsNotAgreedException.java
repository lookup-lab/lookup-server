package com.lookup.server.domain.member;

/** 필수 약관 중 동의하지 않은 것이 있을 때 발생한다. */
public class RequiredTermsNotAgreedException extends RuntimeException {

  public RequiredTermsNotAgreedException() {
    super("Required terms not agreed");
  }
}
