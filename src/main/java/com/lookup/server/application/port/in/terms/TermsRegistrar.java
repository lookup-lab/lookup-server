package com.lookup.server.application.port.in.terms;

import com.lookup.server.domain.terms.Terms;

public interface TermsRegistrar {

  /** 같은 code의 최신 version + 1로 등록하고 이전 버전은 비활성화한다. */
  Terms register(RegisterTermsCommand command);
}
