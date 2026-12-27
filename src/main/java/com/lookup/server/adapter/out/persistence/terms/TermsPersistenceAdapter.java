package com.lookup.server.adapter.out.persistence.terms;

import com.lookup.server.application.port.out.terms.TermsReader;
import com.lookup.server.application.port.out.terms.TermsRepository;
import com.lookup.server.domain.terms.DuplicateTermsVersionException;
import com.lookup.server.domain.terms.Terms;
import com.lookup.server.domain.terms.TermsNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class TermsPersistenceAdapter implements TermsReader, TermsRepository {

  private final TermsJpaRepository repository;

  @Override
  @Transactional(readOnly = true)
  public List<Terms> findAllActive() {
    return repository.findAllByActiveTrueOrderByIdAsc().stream()
        .map(TermsJpaEntity::toDomain)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public int findLatestVersion(String code) {
    return repository.findLatestVersion(code);
  }

  @Override
  @Transactional
  public Optional<Terms> findActiveByIdForUpdate(Long id) {
    return repository.findByIdAndActiveTrue(id).map(TermsJpaEntity::toDomain);
  }

  @Override
  @Transactional
  public Terms save(Terms terms) {
    try {
      return repository.saveAndFlush(TermsJpaEntity.from(terms)).toDomain();
    } catch (DataIntegrityViolationException e) {
      // 유니크 제약은 (code, version) 하나뿐이고 NOT NULL·길이는 앞단 검증이 막으므로
      // 여기서 나는 무결성 위반은 동시 등록 경합으로 본다.
      throw new DuplicateTermsVersionException(e);
    }
  }

  @Override
  @Transactional
  public Terms update(Terms terms) {
    TermsJpaEntity entity = getById(terms.id());
    entity.update(terms.title(), terms.content(), terms.required());
    return entity.toDomain();
  }

  @Override
  @Transactional
  public void deactivate(Long id) {
    getById(id).deactivate();
  }

  @Override
  @Transactional
  public void deactivateOlderThan(String code, int version) {
    repository.deactivateOlderThan(code, version, LocalDateTime.now());
  }

  private TermsJpaEntity getById(Long id) {
    return repository.findById(id).orElseThrow(TermsNotFoundException::new);
  }
}
