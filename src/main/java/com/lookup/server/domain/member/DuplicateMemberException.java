package com.lookup.server.domain.member;

/** 이미 쓰고 있는 아이디, 이메일, 닉네임으로 가입하려 할 때(동시 가입 경합 포함) 발생한다. */
public class DuplicateMemberException extends RuntimeException {

  /** UNSPECIFIED는 동시 가입 경합처럼 어느 항목이 겹쳤는지 특정하지 않은 경우다. */
  public enum Field { LOGIN_ID, EMAIL, NICKNAME, UNSPECIFIED }

  private final Field field;

  public DuplicateMemberException(Field field) {
    super("Member already exists: " + field);
    this.field = field;
  }

  public DuplicateMemberException(Throwable cause) {
    super("Member already exists", cause);
    this.field = Field.UNSPECIFIED;
  }

  public Field field() {
    return field;
  }
}
