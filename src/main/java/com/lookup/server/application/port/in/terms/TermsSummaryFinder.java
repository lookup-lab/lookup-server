package com.lookup.server.application.port.in.terms;

import java.util.List;

public interface TermsSummaryFinder {

  /** 활성 약관의 요약을 돌려준다. */
  List<TermsSummary> findAllSummaries();
}
