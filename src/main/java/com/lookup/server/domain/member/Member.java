package com.lookup.server.domain.member;

/** loginId와 email은 소문자로 정규화된 값이다. 프로필 사진이 없으면 profileImageKey는 null이다. */
public record Member(Long id, String loginId, String passwordHash, String email, String nickname,
    String profileImageKey) {

  /** 해시와 개인정보가 로그에 남지 않게 한다. */
  @Override
  public String toString() {
    return "Member[id=" + id + "]";
  }
}
