package com.lookup.server.adapter.out.persistence.member;

import org.springframework.data.jpa.repository.JpaRepository;

interface MemberJpaRepository extends JpaRepository<MemberJpaEntity, Long> {

  boolean existsByLoginId(String loginId);

  boolean existsByEmail(String email);

  boolean existsByNickname(String nickname);
}
