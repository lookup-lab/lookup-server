package com.lookup.server.application.port.out.member;

public interface MemberReader {

  boolean existsByLoginId(String loginId);

  boolean existsByEmail(String email);

  boolean existsByNickname(String nickname);
}
