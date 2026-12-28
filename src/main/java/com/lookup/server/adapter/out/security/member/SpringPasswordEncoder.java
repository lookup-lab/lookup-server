package com.lookup.server.adapter.out.security.member;

import com.lookup.server.application.port.out.member.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class SpringPasswordEncoder implements PasswordEncoder {

  private final org.springframework.security.crypto.password.PasswordEncoder delegate;

  @Override
  public String encode(String rawPassword) {
    return delegate.encode(rawPassword);
  }
}
