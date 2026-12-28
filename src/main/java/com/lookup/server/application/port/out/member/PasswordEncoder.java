package com.lookup.server.application.port.out.member;

public interface PasswordEncoder {

  /** 비밀번호를 솔트가 포함된 단방향 해시로 바꾼다. */
  String encode(String rawPassword);
}
