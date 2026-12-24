package com.lookup.server.adapter.out.persistence.terms;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lookup.server.adapter.out.persistence.config.JpaAuditingConfig;
import com.lookup.server.adapter.out.persistence.config.SecurityAuditorAware;
import com.lookup.server.domain.terms.DuplicateTermsVersionException;
import com.lookup.server.domain.terms.Terms;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@Import({TermsPersistenceAdapter.class, JpaAuditingConfig.class, SecurityAuditorAware.class})
class TermsPersistenceAdapterTest {

  @Autowired
  TermsPersistenceAdapter adapter;

  private Terms terms(String code, int version) {
    return new Terms(null, code, version, "t", "c", true);
  }

  @Test
  void 최신_버전은_없으면_0이다() {
    assertThat(adapter.findLatestVersion("NONE")).isZero();
    adapter.save(terms("A", 1));
    adapter.save(terms("A", 2));
    assertThat(adapter.findLatestVersion("A")).isEqualTo(2);
  }

  @Test
  void 저장하면_id가_채워진_도메인을_돌려준다() {
    assertThat(adapter.save(terms("A", 1)).id()).isNotNull();
  }

  @Test
  void 이전_버전만_같은_code에서_비활성화한다() {
    adapter.save(terms("A", 1));
    adapter.save(terms("B", 1));
    adapter.save(terms("A", 2));

    adapter.deactivateOlderThan("A", 2);

    assertThat(adapter.findAllActive()).extracting(Terms::code, Terms::version)
        .containsExactlyInAnyOrder(org.assertj.core.groups.Tuple.tuple("B", 1),
            org.assertj.core.groups.Tuple.tuple("A", 2));
  }

  @Test
  void 같은_code_version_중복이면_도메인_예외로_변환한다() {
    adapter.save(terms("A", 1));

    assertThatThrownBy(() -> adapter.save(terms("A", 1)))
        .isInstanceOf(DuplicateTermsVersionException.class);
  }
}
