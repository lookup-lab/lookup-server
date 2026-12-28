package com.lookup.server.adapter.in.web.member;

import com.lookup.server.domain.member.Member;

record MemberResponse(Long id, String loginId, String nickname) {

  static MemberResponse from(Member member) {
    return new MemberResponse(member.id(), member.loginId(), member.nickname());
  }
}
