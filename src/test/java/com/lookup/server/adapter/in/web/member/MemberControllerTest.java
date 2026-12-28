package com.lookup.server.adapter.in.web.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lookup.server.adapter.in.web.config.SecurityConfig;
import com.lookup.server.application.port.in.member.MemberAvailabilityChecker;
import com.lookup.server.application.port.in.member.MemberRegistrar;
import com.lookup.server.application.port.in.member.RegisterMemberCommand;
import com.lookup.server.domain.member.DuplicateMemberException;
import com.lookup.server.domain.member.DuplicateMemberException.Field;
import com.lookup.server.domain.member.InvalidProfileImageException;
import com.lookup.server.domain.member.InvalidTermsException;
import com.lookup.server.domain.member.Member;
import com.lookup.server.domain.member.RequiredTermsNotAgreedException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MemberController.class)
@Import(SecurityConfig.class)
class MemberControllerTest {

  private static final String VALID = """
      {"loginId":"lookup_1","password":"Passw0rd!","passwordConfirm":"Passw0rd!",
       "email":"User@Example.com","nickname":"룩업","agreedTermsIds":[1,2]}""";

  @Autowired
  MockMvc mvc;

  @MockitoBean
  MemberRegistrar memberRegistrar;

  @MockitoBean
  MemberAvailabilityChecker memberAvailabilityChecker;

  private static MockMultipartFile request(String json) {
    return new MockMultipartFile("request", "", MediaType.APPLICATION_JSON_VALUE,
        json.getBytes(StandardCharsets.UTF_8));
  }

  private RegisterMemberCommand capturedCommand() {
    ArgumentCaptor<RegisterMemberCommand> command =
        ArgumentCaptor.forClass(RegisterMemberCommand.class);
    verify(memberRegistrar).register(command.capture());
    return command.getValue();
  }

  private void givenRegistered() {
    given(memberRegistrar.register(any())).willReturn(
        new Member(1L, "lookup_1", "{bcrypt}hash", "user@example.com", "룩업", null));
  }

  @Test
  void 비인증으로_가입하면_201과_공개_정보만_돌려준다() throws Exception {
    givenRegistered();

    mvc.perform(multipart("/api/v1/members").file(request(VALID)))
        .andExpect(status().isCreated())
        .andExpect(content().json("{\"id\":1,\"loginId\":\"lookup_1\",\"nickname\":\"룩업\"}",
            org.springframework.test.json.JsonCompareMode.STRICT));

    RegisterMemberCommand command = capturedCommand();
    assertThat(command.email()).isEqualTo("user@example.com");
    assertThat(command.agreedTermsIds()).isEqualTo(Set.of(1L, 2L));
    assertThat(command.profileImage()).isNull();
  }

  @Test
  void 프로필_사진을_함께_전달한다() throws Exception {
    givenRegistered();

    mvc.perform(multipart("/api/v1/members").file(request(VALID))
            .file(new MockMultipartFile("profileImage", "a.png", "image/png", new byte[] {1, 2})))
        .andExpect(status().isCreated());

    assertThat(capturedCommand().profileImage()).containsExactly(1, 2);
  }

  @Test
  void 빈_파일은_사진이_없는_것으로_본다() throws Exception {
    givenRegistered();

    mvc.perform(multipart("/api/v1/members").file(request(VALID))
            .file(new MockMultipartFile("profileImage", "", "image/png", new byte[0])))
        .andExpect(status().isCreated());

    assertThat(capturedCommand().profileImage()).isNull();
  }

  @ParameterizedTest
  @CsvSource(delimiter = '|', value = {
      "\"lookup_1\"|\"Admin\"|loginId",
      "\"lookup_1\"|\"abc\"|loginId",
      "\"lookup_1\"|null|loginId",
      "Passw0rd!|short1!|password",
      "Passw0rd!|Password!|password",
      "Passw0rd!|Passw0rd|password",
      "Passw0rd!|Pass w0rd!|password",
      "Passw0rd!|비밀번호Passw0rd!|password",
      "Passw0rd!|Xlookup_1!|passwordWithoutLoginId",
      "\"passwordConfirm\":\"Passw0rd!\"|\"passwordConfirm\":\"Passw0rd?\"|passwordConfirmMatched",
      "User@Example.com|not-an-email|email",
      "룩업|<b>|nickname",
      "룩업|a|nickname",
      "[1,2]|null|agreedTermsIds"
  })
  void 입력값이_잘못되면_400과_필드를_알려준다(String from, String to, String field) throws Exception {
    mvc.perform(multipart("/api/v1/members").file(request(VALID.replace(from, to))))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
        .andExpect(jsonPath("$.fields[0]").value(field))
        .andExpect(jsonPath("$.fields.length()").value(1));

    verifyNoInteractions(memberRegistrar);
  }

  @Test
  void 요청_파트가_없으면_400이다() throws Exception {
    mvc.perform(multipart("/api/v1/members"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
  }

  static Stream<Arguments> 도메인_예외() {
    return Stream.of(
        Arguments.of(new DuplicateMemberException(Field.LOGIN_ID), 409, "LOGIN_ID_DUPLICATED"),
        Arguments.of(new DuplicateMemberException(Field.EMAIL), 409, "EMAIL_DUPLICATED"),
        Arguments.of(new DuplicateMemberException(Field.NICKNAME), 409, "NICKNAME_DUPLICATED"),
        Arguments.of(new DuplicateMemberException(new RuntimeException()), 409,
            "MEMBER_DUPLICATED"),
        Arguments.of(new RequiredTermsNotAgreedException(), 400, "REQUIRED_TERMS_NOT_AGREED"),
        Arguments.of(new InvalidTermsException(), 400, "INVALID_TERMS"),
        Arguments.of(new InvalidProfileImageException(), 400, "INVALID_PROFILE_IMAGE"));
  }

  @ParameterizedTest
  @MethodSource("도메인_예외")
  void 도메인_예외를_상태와_코드로_바꾼다(RuntimeException e, int status, String code) throws Exception {
    given(memberRegistrar.register(any())).willThrow(e);

    mvc.perform(multipart("/api/v1/members").file(request(VALID)))
        .andExpect(status().is(status))
        .andExpect(jsonPath("$.code").value(code));
  }

  @Test
  void 비인증으로_사용_가능_여부를_조회한다() throws Exception {
    given(memberAvailabilityChecker.isLoginIdAvailable("lookup_1")).willReturn(true);
    given(memberAvailabilityChecker.isNicknameAvailable("룩업")).willReturn(false);

    mvc.perform(get("/api/v1/members/login-id-availability").param("loginId", "lookup_1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.available").value(true));
    mvc.perform(get("/api/v1/members/nickname-availability").param("nickname", "룩업"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.available").value(false));
  }

  @Test
  void 조회_값이_없거나_형식이_틀리면_400이다() throws Exception {
    mvc.perform(get("/api/v1/members/login-id-availability"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    mvc.perform(get("/api/v1/members/login-id-availability").param("loginId", "A"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
  }

  @Test
  void 허용하지_않은_회원_경로는_401이다() throws Exception {
    mvc.perform(get("/api/v1/members")).andExpect(status().isUnauthorized());
  }

  @Test
  void 문자열_표현에_비밀번호와_해시가_없다() {
    RegisterMemberRequest request = new RegisterMemberRequest("lookup_1", "Passw0rd!",
        "Passw0rd!", "user@example.com", "룩업", Set.of());

    assertThat(request.toString()).doesNotContain("Passw0rd!");
    assertThat(request.toCommand(null).toString()).doesNotContain("Passw0rd!");
    assertThat(new Member(1L, "lookup_1", "hash", "user@example.com", "룩업", null).toString())
        .doesNotContain("hash");
  }
}
