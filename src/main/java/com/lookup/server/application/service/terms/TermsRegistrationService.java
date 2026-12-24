package com.lookup.server.application.service.terms;

import com.lookup.server.application.port.in.terms.RegisterTermsCommand;
import com.lookup.server.application.port.in.terms.TermsRegistrar;
import com.lookup.server.application.port.out.terms.TermsRepository;
import com.lookup.server.domain.terms.Terms;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class TermsRegistrationService implements TermsRegistrar {

  private final TermsRepository termsRepository;

  /** 삽입을 먼저 하고 이전 버전을 끈다. 삽입이 실패하면 전체가 롤백되어 기존 활성 약관이 유지된다. */
  @Override
  @Transactional
  public Terms register(RegisterTermsCommand command) {
    int version = termsRepository.findLatestVersion(command.code()) + 1;
    Terms saved = termsRepository.save(new Terms(null, command.code(), version, command.title(),
        command.content(), command.required()));
    termsRepository.deactivateOlderThan(command.code(), version);
    return saved;
  }
}
