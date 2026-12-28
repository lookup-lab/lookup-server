package com.lookup.server.application.port.in.member;

public interface MemberAvailabilityChecker {

  boolean isLoginIdAvailable(String loginId);

  boolean isNicknameAvailable(String nickname);
}
