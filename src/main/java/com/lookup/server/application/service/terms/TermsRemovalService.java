package com.lookup.server.application.service.terms;

import com.lookup.server.application.port.in.terms.TermsRemover;
import com.lookup.server.application.port.out.terms.TermsRepository;
import com.lookup.server.domain.terms.Terms;
import com.lookup.server.domain.terms.TermsNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class TermsRemovalService implements TermsRemover {

  private final TermsRepository termsRepository;

  @Override
  @Transactional
  public void remove(Long id) {
    Terms terms = termsRepository.findActiveByIdForUpdate(id)
        .orElseThrow(TermsNotFoundException::new);
    termsRepository.deactivate(terms.id());
  }
}
