package com.lookup.server.domain.terms;

/** 약관이 없거나 이미 비활성화되어 수정·삭제할 수 없을 때 발생한다. */
public class TermsNotFoundException extends RuntimeException {

  public TermsNotFoundException() {
    super("Active terms not found");
  }
}
