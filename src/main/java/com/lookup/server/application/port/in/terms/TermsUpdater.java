package com.lookup.server.application.port.in.terms;

import com.lookup.server.domain.terms.Terms;
import com.lookup.server.domain.terms.TermsNotFoundException;

public interface TermsUpdater {

  /** 버전을 올리지 않고 활성 약관의 내용을 교체한다. 활성 약관이 없으면 {@link TermsNotFoundException}. */
  Terms update(UpdateTermsCommand command);
}
