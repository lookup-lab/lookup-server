package com.lookup.server.adapter.out.persistence.terms;

import static org.assertj.core.api.Assertions.assertThat;

import com.lookup.server.adapter.out.persistence.config.JpaAuditingConfig;
import com.lookup.server.adapter.out.persistence.config.SecurityAuditorAware;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@Import({JpaAuditingConfig.class, SecurityAuditorAware.class})
class JpaAuditingTest {

  @Autowired
  TermsJpaRepository repository;

  @Test
  void 미인증이면_시간만_채워지고_생성자는_null() {
    TermsJpaEntity saved = repository.saveAndFlush(new TermsJpaEntity("A", 1, "t", "c", true));

    assertThat(saved.getCreatedAt()).isNotNull();
    assertThat(saved.getUpdatedAt()).isNotNull();
    assertThat(saved.getCreatedBy()).isNull();
  }

  @Test
  @WithMockUser(username = "1")
  void 인증되면_생성자와_수정자가_채워진다() {
    TermsJpaEntity saved = repository.saveAndFlush(new TermsJpaEntity("B", 1, "t", "c", true));

    assertThat(saved.getCreatedBy()).isEqualTo("1");
    assertThat(saved.getUpdatedBy()).isEqualTo("1");
  }
}
