package com.lookup.server.adapter.in.web.terms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lookup.server.adapter.in.web.config.SecurityConfig;
import com.lookup.server.application.port.in.terms.RegisterTermsCommand;
import com.lookup.server.application.port.in.terms.TermsFinder;
import com.lookup.server.application.port.in.terms.TermsRegistrar;
import com.lookup.server.application.port.in.terms.TermsRemover;
import com.lookup.server.application.port.in.terms.TermsUpdater;
import com.lookup.server.application.port.in.terms.UpdateTermsCommand;
import com.lookup.server.domain.terms.DuplicateTermsVersionException;
import com.lookup.server.domain.terms.Terms;
import com.lookup.server.domain.terms.TermsNotFoundException;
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

  @MockitoBean
  TermsUpdater termsUpdater;

  @MockitoBean
  TermsRemover termsRemover;

  private static final String VALID =
      "{\"code\":\"TOS\",\"title\":\"t\",\"content\":\"c\",\"required\":true}";

  private static final String VALID_UPDATE =
      "{\"title\":\"t2\",\"content\":\"c2\",\"required\":false}";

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

  @Test
  @WithMockUser
  void 수정하면_200과_수정된_약관을_돌려준다() throws Exception {
    given(termsUpdater.update(new UpdateTermsCommand(1L, "t2", "c2", false)))
        .willReturn(new Terms(1L, "TOS", 2, "t2", "c2", false));

    mvc.perform(put("/api/v1/terms/1").contentType(MediaType.APPLICATION_JSON)
            .content(VALID_UPDATE))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.version").value(2))
        .andExpect(jsonPath("$.title").value("t2"))
        .andExpect(jsonPath("$.required").value(false));
  }

  @Test
  @WithMockUser
  void 수정_검증_실패는_400이다() throws Exception {
    mvc.perform(put("/api/v1/terms/1").contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\":\"\",\"content\":\"c\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
  }

  @Test
  @WithMockUser
  void 숫자가_아닌_id는_400이다() throws Exception {
    mvc.perform(put("/api/v1/terms/abc").contentType(MediaType.APPLICATION_JSON)
            .content(VALID_UPDATE))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
  }

  @Test
  @WithMockUser
  void 없는_약관_수정은_404이다() throws Exception {
    given(termsUpdater.update(any(UpdateTermsCommand.class)))
        .willThrow(new TermsNotFoundException());

    mvc.perform(put("/api/v1/terms/1").contentType(MediaType.APPLICATION_JSON)
            .content(VALID_UPDATE))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("TERMS_NOT_FOUND"));
  }

  @Test
  void 비인증_수정은_401이다() throws Exception {
    mvc.perform(put("/api/v1/terms/1").contentType(MediaType.APPLICATION_JSON)
            .content(VALID_UPDATE))
        .andExpect(status().isUnauthorized());
  }

  @Test
  @WithMockUser
  void 삭제하면_204와_빈_본문을_돌려준다() throws Exception {
    mvc.perform(delete("/api/v1/terms/1"))
        .andExpect(status().isNoContent())
        .andExpect(content().string(""));

    verify(termsRemover).remove(1L);
  }

  @Test
  @WithMockUser
  void 없는_약관_삭제는_404이다() throws Exception {
    willThrow(new TermsNotFoundException()).given(termsRemover).remove(1L);

    mvc.perform(delete("/api/v1/terms/1"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("TERMS_NOT_FOUND"));
  }

  @Test
  @WithMockUser
  void 숫자가_아닌_id_삭제는_400이다() throws Exception {
    mvc.perform(delete("/api/v1/terms/abc"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
  }

  @Test
  void 비인증_삭제는_401이다() throws Exception {
    mvc.perform(delete("/api/v1/terms/1"))
        .andExpect(status().isUnauthorized());
  }
}
