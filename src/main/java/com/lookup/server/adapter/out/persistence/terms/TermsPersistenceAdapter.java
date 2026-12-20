package com.lookup.server.adapter.out.persistence.terms;

import com.lookup.server.application.port.out.terms.TermsReader;
import com.lookup.server.domain.terms.Terms;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class TermsPersistenceAdapter implements TermsReader {

  private final TermsJpaRepository repository;

  @Override
  @Transactional(readOnly = true)
  public List<Terms> findAllActive() {
    return repository.findAllByActiveTrueOrderByIdAsc().stream()
        .map(e -> new Terms(e.getId(), e.getCode(), e.getVersion(), e.getTitle(), e.getContent(),
            e.isRequired()))
        .toList();
  }
}
