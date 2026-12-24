package com.lookup.server.application.service.terms;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;

import com.lookup.server.application.port.in.terms.RegisterTermsCommand;
import com.lookup.server.application.port.out.terms.TermsRepository;
import com.lookup.server.domain.terms.Terms;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TermsRegistrationServiceTest {

  @Mock
  TermsRepository repository;

  private final RegisterTermsCommand command = new RegisterTermsCommand("TOS", "title", "body", true);

  @Test
  void 첫_등록은_버전_1이다() {
    given(repository.findLatestVersion("TOS")).willReturn(0);
    given(repository.save(any(Terms.class))).willAnswer(i -> i.getArgument(0));

    new TermsRegistrationService(repository).register(command);

    ArgumentCaptor<Terms> saved = ArgumentCaptor.forClass(Terms.class);
    org.mockito.Mockito.verify(repository).save(saved.capture());
    assertThat(saved.getValue().version()).isEqualTo(1);
    assertThat(saved.getValue().id()).isNull();
  }

  @Test
  void 개정은_최신버전_다음이고_저장한_뒤_이전_버전을_비활성화한다() {
    given(repository.findLatestVersion("TOS")).willReturn(3);
    given(repository.save(any(Terms.class))).willAnswer(i -> i.getArgument(0));

    Terms result = new TermsRegistrationService(repository).register(command);

    assertThat(result.version()).isEqualTo(4);
    InOrder order = inOrder(repository);
    order.verify(repository).save(any(Terms.class));
    order.verify(repository).deactivateOlderThan("TOS", 4);
  }
}
