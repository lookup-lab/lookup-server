package com.lookup.server.adapter.out.file.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lookup.server.domain.member.InvalidProfileImageException;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocalProfileImageStorageTest {

  @TempDir
  Path tempDir;

  Path directory;
  LocalProfileImageStorage storage;

  @BeforeEach
  void setUp() {
    directory = tempDir.resolve("images");
    storage = new LocalProfileImageStorage(new ProfileImageSanitizer(), directory);
  }

  private static byte[] image(String format, int width, int height) throws IOException {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), format, out);
    return out.toByteArray();
  }

  private BufferedImage read(String key) throws IOException {
    return ImageIO.read(directory.resolve(key).toFile());
  }

  @Test
  void 큰_사진은_비율을_지키며_512px로_줄이고_삭제할_수_있다() throws IOException {
    String key = storage.store(image("png", 1024, 512));

    assertThat(key).matches("[0-9a-f-]{36}\\.png");
    assertThat(read(key).getWidth()).isEqualTo(512);
    assertThat(read(key).getHeight()).isEqualTo(256);

    storage.delete(key);
    assertThat(directory.resolve(key)).doesNotExist();
  }

  @Test
  void 작은_사진은_키우지_않는다() throws IOException {
    String key = storage.store(image("jpg", 100, 50));

    assertThat(key).endsWith(".jpg");
    assertThat(read(key).getWidth()).isEqualTo(100);
    assertThat(read(key).getHeight()).isEqualTo(50);
  }

  @Test
  void EXIF_회전은_반영하고_메타데이터와_덧붙은_데이터는_없앤다() throws IOException {
    byte[] jpeg = image("jpg", 200, 100);
    // Orientation=6(시계 방향 90도)만 있는 EXIF 뒤에 표식을 붙인다.
    byte[] exif = HexFormat.of().parseHex("457869660000"
        + "4d4d002a00000008" + "0001" + "011200030000000100060000" + "00000000");
    byte[] secret = "SECRET".getBytes(StandardCharsets.US_ASCII);
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    out.write(jpeg, 0, 2);
    out.write(new byte[] {(byte) 0xFF, (byte) 0xE1, 0, (byte) (2 + exif.length + secret.length)});
    out.write(exif);
    out.write(secret);
    out.write(Arrays.copyOfRange(jpeg, 2, jpeg.length));
    out.write("<script>SECRET</script>".getBytes(StandardCharsets.US_ASCII));

    String key = storage.store(out.toByteArray());

    assertThat(read(key).getWidth()).isEqualTo(100);
    assertThat(read(key).getHeight()).isEqualTo(200);
    assertThat(new String(Files.readAllBytes(directory.resolve(key)), StandardCharsets.ISO_8859_1))
        .doesNotContain("SECRET", "Exif");
  }

  @Test
  void 이미지가_아니거나_허용하지_않은_형식이면_거부하고_파일을_남기지_않는다() throws IOException {
    assertRejected("<svg onload=alert(1)>".getBytes(StandardCharsets.UTF_8));
    assertRejected(image("gif", 10, 10));
  }

  @Test
  void 손상된_사진은_거부한다() throws IOException {
    assertRejected(Arrays.copyOf(image("png", 300, 300), 60));
  }

  @Test
  void 가로나_세로가_4096px를_넘으면_거부한다() throws IOException {
    assertRejected(image("png", 4097, 1));
    assertRejected(image("png", 1, 4097));
  }

  private void assertRejected(byte[] image) {
    assertThatThrownBy(() -> storage.store(image))
        .isInstanceOf(InvalidProfileImageException.class);
    assertThat(directory).doesNotExist();
  }
}
