package com.lookup.server;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lookup.server.application.port.out.member.MemberRepository;
import com.lookup.server.domain.member.DuplicateMemberException;
import com.lookup.server.domain.member.Member;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/** 실제 서버에 multipart 요청을 보내 가입 전체 흐름을 확인한다. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class MemberRegistrationIntegrationTest {

  @TempDir
  static Path directory;

  @DynamicPropertySource
  static void properties(DynamicPropertyRegistry registry) {
    registry.add("app.profile-image.directory", () -> directory.toString());
    registry.add("spring.datasource.url",
        () -> "jdbc:h2:mem:member-integration;MODE=MySQL;DB_CLOSE_DELAY=-1");
  }

  @LocalServerPort
  int port;

  @Autowired
  JdbcTemplate jdbc;

  @Autowired
  PasswordEncoder passwordEncoder;

  @Autowired
  MemberRepository memberRepository;

  @BeforeEach
  void setUp() {
    jdbc.update("delete from member_terms_agreement");
    jdbc.update("delete from member");
    jdbc.update("delete from terms");
    jdbc.update("insert into terms (id, code, version, title, content, required, active, "
        + "created_at, updated_at) values (100, 'TOS', 1, 't', 'c', true, true, now(), now())");
  }

  @SuppressWarnings("unchecked")
  private ResponseEntity<Map<String, Object>> register(String loginId, String email,
      String nickname, byte[] image) {
    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    HttpHeaders json = new HttpHeaders();
    json.setContentType(MediaType.APPLICATION_JSON);
    body.add("request", new HttpEntity<>(Map.of("loginId", loginId, "password", "Passw0rd!",
        "passwordConfirm", "Passw0rd!", "email", email, "nickname", nickname,
        "agreedTermsIds", Set.of(100)), json));
    if (image != null) {
      body.add("profileImage", new ByteArrayResource(image) {
        @Override
        public String getFilename() {
          return "../../evil.png";
        }
      });
    }
    return (ResponseEntity<Map<String, Object>>) (ResponseEntity<?>) RestClient.create()
        .post().uri("http://localhost:" + port + "/api/v1/members")
        .contentType(MediaType.MULTIPART_FORM_DATA).body(body).retrieve()
        .onStatus(status -> true, (request, response) -> { })
        .toEntity(Map.class);
  }

  @Test
  void 가입하면_회원과_동의_이력과_사진이_저장된다() throws IOException {
    ByteArrayOutputStream png = new ByteArrayOutputStream();
    ImageIO.write(new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB), "png", png);

    ResponseEntity<Map<String, Object>> response =
        register("lookup", "User@Example.com", "룩업", png.toByteArray());

    assertThat(response.getStatusCode().value()).isEqualTo(201);
    assertThat(response.getBody()).containsOnlyKeys("id", "loginId", "nickname");
    Map<String, Object> row = jdbc.queryForMap("select * from member");
    assertThat(row.get("email")).isEqualTo("user@example.com");
    String hash = (String) row.get("password_hash");
    assertThat(hash).startsWith("{bcrypt}");
    assertThat(passwordEncoder.matches("Passw0rd!", hash)).isTrue();
    assertThat(directory.resolve((String) row.get("profile_image_key"))).exists();
    assertThat(jdbc.queryForObject("select count(*) from member_terms_agreement", Integer.class))
        .isEqualTo(1);

    ResponseEntity<Map<String, Object>> again = register("lookup", "c@d.com", "other", null);
    assertThat(again.getStatusCode().value()).isEqualTo(409);
    assertThat(again.getBody()).containsEntry("code", "LOGIN_ID_DUPLICATED");
  }

  @ParameterizedTest
  @ValueSource(ints = {5 * 1024 * 1024 + 1, 10 * 1024 * 1024})
  void 사진이_5MB를_넘으면_413이다(int size) {
    ResponseEntity<Map<String, Object>> response =
        register("lookup", "a@b.com", "nick", new byte[size]);

    assertThat(response.getStatusCode().value()).isEqualTo(413);
    assertThat(response.getBody()).containsEntry("code", "FILE_TOO_LARGE");
  }

  @Test
  void 유니크_위반이_나도_입력값을_로그에_남기지_않는다(CapturedOutput output) {
    memberRepository.save(new Member(null, "user1", "h", "secret@b.com", "n1", null), Set.of());

    assertThatThrownBy(() -> memberRepository.save(
            new Member(null, "user2", "h", "secret@b.com", "n2", null), Set.of()))
        .isInstanceOf(DuplicateMemberException.class);

    assertThat(output.getAll()).doesNotContain("secret@b.com");
  }
}
