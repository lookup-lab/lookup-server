package com.lookup.server.adapter.out.file.member;

import com.lookup.server.adapter.out.file.member.ProfileImageSanitizer.SanitizedImage;
import com.lookup.server.application.port.out.member.ProfileImageStorage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** key는 서버가 만든 파일명이다. 사용자가 보낸 파일명은 경로에 쓰지 않는다. */
@Component
class LocalProfileImageStorage implements ProfileImageStorage {

  private final ProfileImageSanitizer sanitizer;
  private final Path directory;

  LocalProfileImageStorage(ProfileImageSanitizer sanitizer,
      @Value("${app.profile-image.directory}") Path directory) {
    this.sanitizer = sanitizer;
    this.directory = directory;
  }

  @Override
  public String store(byte[] image) {
    SanitizedImage sanitized = sanitizer.sanitize(image);
    String key = UUID.randomUUID() + "." + sanitized.extension();
    try {
      Files.createDirectories(directory);
      Files.write(directory.resolve(key), sanitized.content());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return key;
  }

  @Override
  public void delete(String key) {
    try {
      Files.deleteIfExists(directory.resolve(key));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
