package com.lookup.server.application.service.member;

import com.lookup.server.application.port.in.member.MemberAvailabilityChecker;
import com.lookup.server.application.port.out.member.MemberReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class MemberAvailabilityService implements MemberAvailabilityChecker {

  private final MemberReader memberReader;

  @Override
  public boolean isLoginIdAvailable(String loginId) {
    return !memberReader.existsByLoginId(loginId);
  }

  @Override
  public boolean isNicknameAvailable(String nickname) {
    return !memberReader.existsByNickname(nickname);
  }
}
