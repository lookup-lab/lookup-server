package com.lookup.server.application.service.terms;

import com.lookup.server.application.port.in.terms.TermsFinder;
import com.lookup.server.application.port.out.terms.TermsReader;
import com.lookup.server.domain.terms.Terms;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class TermsService implements TermsFinder {

  private final TermsReader termsReader;

  @Override
  public List<Terms> findAll() {
    return termsReader.findAllActive();
  }
}
