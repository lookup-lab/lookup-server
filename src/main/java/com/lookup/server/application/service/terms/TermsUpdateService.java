package com.lookup.server.application.service.terms;

import com.lookup.server.application.port.in.terms.TermsUpdater;
import com.lookup.server.application.port.in.terms.UpdateTermsCommand;
import com.lookup.server.application.port.out.terms.TermsRepository;
import com.lookup.server.domain.terms.Terms;
import com.lookup.server.domain.terms.TermsNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class TermsUpdateService implements TermsUpdater {

  private final TermsRepository termsRepository;

  @Override
  @Transactional
  public Terms update(UpdateTermsCommand command) {
    Terms terms = termsRepository.findActiveByIdForUpdate(command.id())
        .orElseThrow(TermsNotFoundException::new);
    return termsRepository.update(
        terms.update(command.title(), command.content(), command.required()));
  }
}
