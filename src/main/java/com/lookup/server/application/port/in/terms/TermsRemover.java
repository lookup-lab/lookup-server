package com.lookup.server.application.port.in.terms;

import com.lookup.server.domain.terms.TermsNotFoundException;

public interface TermsRemover {

  /** 행은 남기고 활성 약관을 비활성화한다. 활성 약관이 없으면 {@link TermsNotFoundException}. */
  void remove(Long id);
}
