package com.lookup.server.application.service.terms;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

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
class TermsRemovalServiceTest {

  @Mock
  TermsRepository repository;

  @InjectMocks
  TermsRemovalService service;

  @Test
  void 활성_약관을_비활성화한다() {
    given(repository.findActiveByIdForUpdate(1L))
        .willReturn(Optional.of(new Terms(1L, "TOS", 3, "t", "c", true)));

    service.remove(1L);

    verify(repository).deactivate(1L);
  }

  @Test
  void 활성_약관이_없으면_비활성화하지_않는다() {
    given(repository.findActiveByIdForUpdate(1L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> service.remove(1L)).isInstanceOf(TermsNotFoundException.class);

    verify(repository, never()).deactivate(any());
  }
}
