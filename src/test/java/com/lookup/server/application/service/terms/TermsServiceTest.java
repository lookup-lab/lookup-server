package com.lookup.server.application.service.terms;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import com.lookup.server.application.port.in.terms.TermsSummary;
import com.lookup.server.application.port.out.terms.TermsReader;
import com.lookup.server.domain.terms.Terms;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TermsServiceTest {

  @Mock
  TermsReader reader;

  @InjectMocks
  TermsService service;

  @Test
  void 활성_약관의_id와_필수_여부를_요약한다() {
    given(reader.findAllActive()).willReturn(List.of(
        new Terms(1L, "TOS", 1, "t", "c", true), new Terms(2L, "MKT", 1, "t", "c", false)));

    assertThat(service.findAllSummaries())
        .containsExactly(new TermsSummary(1L, true), new TermsSummary(2L, false));
  }
}
