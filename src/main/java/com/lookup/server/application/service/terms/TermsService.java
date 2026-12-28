package com.lookup.server.application.service.terms;

import com.lookup.server.application.port.in.terms.TermsFinder;
import com.lookup.server.application.port.in.terms.TermsSummary;
import com.lookup.server.application.port.in.terms.TermsSummaryFinder;
import com.lookup.server.application.port.out.terms.TermsReader;
import com.lookup.server.domain.terms.Terms;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class TermsService implements TermsFinder, TermsSummaryFinder {

  private final TermsReader termsReader;

  @Override
  public List<Terms> findAll() {
    return termsReader.findAllActive();
  }

  @Override
  public List<TermsSummary> findAllSummaries() {
    return termsReader.findAllActive().stream()
        .map(terms -> new TermsSummary(terms.id(), terms.required()))
        .toList();
  }
}
