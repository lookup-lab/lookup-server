package com.lookup.server.adapter.out.persistence.terms;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface TermsJpaRepository extends JpaRepository<TermsJpaEntity, Long> {

  List<TermsJpaEntity> findAllByActiveTrueOrderByIdAsc();

  @Query("select coalesce(max(t.version), 0) from TermsJpaEntity t where t.code = :code")
  int findLatestVersion(@Param("code") String code);

  // 벌크 업데이트는 감사 리스너를 거치지 않으므로 updatedAt을 직접 갱신한다.
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update TermsJpaEntity t set t.active = false, t.updatedAt = :now "
      + "where t.code = :code and t.version < :version and t.active = true")
  void deactivateOlderThan(@Param("code") String code, @Param("version") int version,
      @Param("now") LocalDateTime now);
}
