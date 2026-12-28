package com.lookup.server.adapter.out.persistence.member;

import com.lookup.server.application.port.out.member.MemberReader;
import com.lookup.server.application.port.out.member.MemberRepository;
import com.lookup.server.domain.member.DuplicateMemberException;
import com.lookup.server.domain.member.Member;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class MemberPersistenceAdapter implements MemberReader, MemberRepository {

  private final MemberJpaRepository memberRepository;
  private final TermsAgreementJpaRepository termsAgreementRepository;

  @Override
  @Transactional(readOnly = true)
  public boolean existsByLoginId(String loginId) {
    return memberRepository.existsByLoginId(loginId);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existsByEmail(String email) {
    return memberRepository.existsByEmail(email);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existsByNickname(String nickname) {
    return memberRepository.existsByNickname(nickname);
  }

  @Override
  @Transactional
  public Member save(Member member, Set<Long> agreedTermsIds) {
    Member saved = saveMember(member);
    termsAgreementRepository.saveAll(agreedTermsIds.stream()
        .map(termsId -> new TermsAgreementJpaEntity(saved.id(), termsId))
        .toList());
    return saved;
  }

  private Member saveMember(Member member) {
    try {
      return memberRepository.saveAndFlush(MemberJpaEntity.from(member)).toDomain();
    } catch (DataIntegrityViolationException e) {
      // 항목별 중복은 서비스가 먼저 확인하므로 여기서 나는 유니크 위반은 동시 가입 경합이다.
      throw new DuplicateMemberException(e);
    }
  }
}
