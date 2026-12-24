package com.lookup.server.adapter.in.web.terms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lookup.server.adapter.in.web.config.SecurityConfig;
import com.lookup.server.application.port.in.terms.RegisterTermsCommand;
import com.lookup.server.application.port.in.terms.TermsFinder;
import com.lookup.server.application.port.in.terms.TermsRegistrar;
import com.lookup.server.domain.terms.DuplicateTermsVersionException;
import com.lookup.server.domain.terms.Terms;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TermsController.class)
@Import(SecurityConfig.class)
class TermsControllerTest {

  @Autowired
  MockMvc mvc;

  @MockitoBean
  TermsFinder termsFinder;

  @MockitoBean
  TermsRegistrar termsRegistrar;

  private static final String VALID =
      "{\"code\":\"TOS\",\"title\":\"t\",\"content\":\"c\",\"required\":true}";

  @Test
  @WithMockUser
  void 등록하면_201과_응답을_돌려준다() throws Exception {
    given(termsRegistrar.register(any(RegisterTermsCommand.class)))
        .willReturn(new Terms(1L, "TOS", 2, "t", "c", true));

    mvc.perform(post("/api/v1/terms").contentType(MediaType.APPLICATION_JSON).content(VALID))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.version").value(2));
  }

  @Test
  @WithMockUser
  void 검증_실패는_400이다() throws Exception {
    String invalid = "{\"code\":\"tos\",\"title\":\"\",\"content\":\"c\"}";

    mvc.perform(post("/api/v1/terms").contentType(MediaType.APPLICATION_JSON).content(invalid))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
  }

  @Test
  @WithMockUser
  void 버전_충돌은_409이다() throws Exception {
    given(termsRegistrar.register(any(RegisterTermsCommand.class)))
        .willThrow(new DuplicateTermsVersionException());

    mvc.perform(post("/api/v1/terms").contentType(MediaType.APPLICATION_JSON).content(VALID))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("TERMS_VERSION_CONFLICT"));
  }

  @Test
  void 비인증은_401이다() throws Exception {
    mvc.perform(post("/api/v1/terms").contentType(MediaType.APPLICATION_JSON).content(VALID))
        .andExpect(status().isUnauthorized());
  }
}
