package com.lookup.server.application.service.terms;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.lookup.server.application.port.in.terms.UpdateTermsCommand;
import com.lookup.server.application.port.out.terms.TermsRepository;
import com.lookup.server.domain.terms.Terms;
import com.lookup.server.domain.terms.TermsNotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TermsUpdateServiceTest {

  @Mock
  TermsRepository repository;

  @InjectMocks
  TermsUpdateService service;

  private final UpdateTermsCommand command = new UpdateTermsCommand(1L, "new", "new body", false);

  @Test
  void 식별_정보는_유지하고_내용만_바꾼다() {
    Terms expected = new Terms(1L, "TOS", 3, "new", "new body", false);
    given(repository.findActiveByIdForUpdate(1L))
        .willReturn(Optional.of(new Terms(1L, "TOS", 3, "old", "old body", true)));
    given(repository.update(any(Terms.class))).willAnswer(i -> i.getArgument(0));

    assertThat(service.update(command)).isEqualTo(expected);
  }

  @Test
  void 활성_약관이_없으면_수정하지_않는다() {
    given(repository.findActiveByIdForUpdate(1L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> service.update(command)).isInstanceOf(TermsNotFoundException.class);

    verify(repository, never()).update(any());
  }
}
