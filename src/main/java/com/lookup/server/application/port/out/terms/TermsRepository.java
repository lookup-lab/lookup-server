package com.lookup.server.application.port.out.terms;

import com.lookup.server.domain.terms.DuplicateTermsVersionException;
import com.lookup.server.domain.terms.Terms;
import java.util.Optional;

public interface TermsRepository {

  /** 등록된 최신 version. 없으면 0. */
  int findLatestVersion(String code);

  /** 활성 약관을 잠그고 조회한다. 잠금은 호출한 트랜잭션이 끝날 때까지 유지된다. */
  Optional<Terms> findActiveByIdForUpdate(Long id);

  /** 활성 상태로 저장한다. (code, version) 중복이면 {@link DuplicateTermsVersionException}. */
  Terms save(Terms terms);

  /** 이미 저장된 약관의 title, content, required를 교체한다. */
  Terms update(Terms terms);

  /** 약관 하나를 비활성화한다. 행은 남는다. */
  void deactivate(Long id);

  /** 같은 code에서 version이 더 낮은 활성 약관을 비활성화한다. */
  void deactivateOlderThan(String code, int version);
}
