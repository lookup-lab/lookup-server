package com.lookup.server.application.port.in.member;

import java.util.Set;

/** 프로필 사진이 없으면 profileImage는 null이다. */
public record RegisterMemberCommand(String loginId, String password, String email, String nickname,
    Set<Long> agreedTermsIds, byte[] profileImage) {

  /** 비밀번호와 개인정보가 로그에 남지 않게 한다. */
  @Override
  public String toString() {
    return "RegisterMemberCommand[masked]";
  }
}
