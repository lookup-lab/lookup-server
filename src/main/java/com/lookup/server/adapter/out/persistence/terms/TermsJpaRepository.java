package com.lookup.server.adapter.out.persistence.terms;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface TermsJpaRepository extends JpaRepository<TermsJpaEntity, Long> {

  List<TermsJpaEntity> findAllByActiveTrueOrderByIdAsc();
}
