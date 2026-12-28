package com.lookup.server.application.port.in.member;

import com.lookup.server.domain.member.DuplicateMemberException;
import com.lookup.server.domain.member.InvalidProfileImageException;
import com.lookup.server.domain.member.InvalidTermsException;
import com.lookup.server.domain.member.Member;
import com.lookup.server.domain.member.RequiredTermsNotAgreedException;

public interface MemberRegistrar {

  /**
   * 회원과 약관 동의 이력을 함께 저장한다.
   *
   * @throws DuplicateMemberException 아이디, 이메일, 닉네임이 이미 쓰이고 있을 때
   * @throws InvalidTermsException 활성 상태가 아닌 약관에 동의했을 때
   * @throws RequiredTermsNotAgreedException 필수 약관 동의가 빠졌을 때
   * @throws InvalidProfileImageException 프로필 사진을 받을 수 없을 때
   */
  Member register(RegisterMemberCommand command);
}
