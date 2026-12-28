package com.lookup.server.application.port.out.member;

import com.lookup.server.domain.member.DuplicateMemberException;
import com.lookup.server.domain.member.Member;
import java.util.Set;

public interface MemberRepository {

  /**
   * 회원과 약관 동의 이력을 한 트랜잭션으로 저장한다.
   * 아이디, 이메일, 닉네임이 중복이면 {@link DuplicateMemberException}.
   */
  Member save(Member member, Set<Long> agreedTermsIds);
}
