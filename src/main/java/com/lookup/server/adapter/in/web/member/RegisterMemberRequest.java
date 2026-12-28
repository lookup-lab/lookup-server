package com.lookup.server.adapter.in.web.member;

import com.lookup.server.application.port.in.member.RegisterMemberCommand;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import java.util.Set;

record RegisterMemberRequest(
    @NotNull @Pattern(regexp = LOGIN_ID_PATTERN) String loginId,
    @NotNull @Pattern(regexp = PASSWORD_PATTERN) String password,
    @NotNull String passwordConfirm,
    @NotBlank @Email @Size(max = 254) String email,
    @NotNull @Pattern(regexp = NICKNAME_PATTERN) String nickname,
    @NotNull @Size(max = 50) Set<@NotNull Long> agreedTermsIds) {

  static final String LOGIN_ID_PATTERN = "^[a-z][a-z0-9_]{3,19}$";
  static final String NICKNAME_PATTERN = "^[가-힣A-Za-z0-9_]{2,12}$";

  // 공백 없는 ASCII 8~64자. bcrypt는 72바이트까지만 처리하므로 멀티바이트 문자를 받지 않는다.
  static final String PASSWORD_PATTERN =
      "^(?=.*[A-Za-z])(?=.*[0-9])(?=.*[^A-Za-z0-9])[!-~]{8,64}$";

  @AssertTrue
  boolean isPasswordConfirmMatched() {
    return password == null || password.equals(passwordConfirm);
  }

  @AssertTrue
  boolean isPasswordWithoutLoginId() {
    return password == null || loginId == null || loginId.isEmpty()
        || !password.toLowerCase(Locale.ROOT).contains(loginId);
  }

  RegisterMemberCommand toCommand(byte[] profileImage) {
    return new RegisterMemberCommand(loginId, password, email.toLowerCase(Locale.ROOT), nickname,
        agreedTermsIds, profileImage);
  }

  /** 비밀번호와 개인정보가 로그에 남지 않게 한다. */
  @Override
  public String toString() {
    return "RegisterMemberRequest[masked]";
  }
}
