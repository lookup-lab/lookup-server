package com.lookup.server.application.service.member;

import com.lookup.server.application.port.in.member.MemberRegistrar;
import com.lookup.server.application.port.in.member.RegisterMemberCommand;
import com.lookup.server.application.port.in.terms.TermsSummary;
import com.lookup.server.application.port.in.terms.TermsSummaryFinder;
import com.lookup.server.application.port.out.member.MemberReader;
import com.lookup.server.application.port.out.member.MemberRepository;
import com.lookup.server.application.port.out.member.PasswordEncoder;
import com.lookup.server.application.port.out.member.ProfileImageStorage;
import com.lookup.server.domain.member.DuplicateMemberException;
import com.lookup.server.domain.member.DuplicateMemberException.Field;
import com.lookup.server.domain.member.InvalidTermsException;
import com.lookup.server.domain.member.Member;
import com.lookup.server.domain.member.RequiredTermsNotAgreedException;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class MemberRegistrationService implements MemberRegistrar {

  private final MemberReader memberReader;
  private final MemberRepository memberRepository;
  private final TermsSummaryFinder termsSummaryFinder;
  private final PasswordEncoder passwordEncoder;
  private final ProfileImageStorage profileImageStorage;

  /**
   * 해시와 이미지 처리 동안 DB 커넥션을 잡지 않도록 여기에는 트랜잭션을 걸지 않는다.
   * 저장은 MemberRepository가 한 트랜잭션으로 처리하므로 커밋까지 실패를 확인하고 사진을 지울 수 있다.
   */
  @Override
  public Member register(RegisterMemberCommand command) {
    validateNotDuplicated(command);
    validateTerms(command.agreedTermsIds());

    String passwordHash = passwordEncoder.encode(command.password());
    String profileImageKey = command.profileImage() == null
        ? null : profileImageStorage.store(command.profileImage());
    try {
      return memberRepository.save(new Member(null, command.loginId(), passwordHash,
          command.email(), command.nickname(), profileImageKey), command.agreedTermsIds());
    } catch (RuntimeException e) {
      deleteProfileImage(profileImageKey, e);
      throw e;
    }
  }

  private void validateNotDuplicated(RegisterMemberCommand command) {
    if (memberReader.existsByLoginId(command.loginId())) {
      throw new DuplicateMemberException(Field.LOGIN_ID);
    }
    if (memberReader.existsByNickname(command.nickname())) {
      throw new DuplicateMemberException(Field.NICKNAME);
    }
    if (memberReader.existsByEmail(command.email())) {
      throw new DuplicateMemberException(Field.EMAIL);
    }
  }

  private void validateTerms(Set<Long> agreedTermsIds) {
    List<TermsSummary> activeTerms = termsSummaryFinder.findAllSummaries();
    if (!activeTerms.stream().map(TermsSummary::id).toList().containsAll(agreedTermsIds)) {
      throw new InvalidTermsException();
    }
    if (activeTerms.stream()
        .anyMatch(terms -> terms.required() && !agreedTermsIds.contains(terms.id()))) {
      throw new RequiredTermsNotAgreedException();
    }
  }

  /** 삭제까지 실패해도 원래 예외를 가리지 않는다. */
  private void deleteProfileImage(String key, RuntimeException original) {
    if (key == null) {
      return;
    }
    try {
      profileImageStorage.delete(key);
    } catch (RuntimeException e) {
      original.addSuppressed(e);
    }
  }
}
