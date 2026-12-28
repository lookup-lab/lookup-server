package com.lookup.server.domain.member;

/** 프로필 사진이 허용된 형식이 아니거나, 너무 크거나, 손상되었을 때 발생한다. */
public class InvalidProfileImageException extends RuntimeException {

  public InvalidProfileImageException() {
    super("Invalid profile image");
  }

  public InvalidProfileImageException(Throwable cause) {
    super("Invalid profile image", cause);
  }
}
