package com.lookup.server.adapter.out.persistence.terms;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface TermsJpaRepository extends JpaRepository<TermsJpaEntity, Long> {

  List<TermsJpaEntity> findAllByActiveTrueOrderByIdAsc();

  // 동시 수정·개정을 직렬화한다. 잠그지 않으면 그 사이 비활성화된 약관을 되살려 쓸 수 있다.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<TermsJpaEntity> findByIdAndActiveTrue(Long id);

  @Query("select coalesce(max(t.version), 0) from TermsJpaEntity t where t.code = :code")
  int findLatestVersion(@Param("code") String code);

  // 벌크 업데이트는 감사 리스너를 거치지 않으므로 updatedAt을 직접 갱신한다.
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update TermsJpaEntity t set t.active = false, t.updatedAt = :now "
      + "where t.code = :code and t.version < :version and t.active = true")
  void deactivateOlderThan(@Param("code") String code, @Param("version") int version,
      @Param("now") LocalDateTime now);
}
