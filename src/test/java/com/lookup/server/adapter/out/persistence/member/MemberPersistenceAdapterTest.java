package com.lookup.server.adapter.out.persistence.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lookup.server.adapter.out.persistence.config.JpaAuditingConfig;
import com.lookup.server.adapter.out.persistence.config.SecurityAuditorAware;
import com.lookup.server.domain.member.DuplicateMemberException;
import com.lookup.server.domain.member.DuplicateMemberException.Field;
import com.lookup.server.domain.member.Member;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@Import({MemberPersistenceAdapter.class, JpaAuditingConfig.class, SecurityAuditorAware.class})
class MemberPersistenceAdapterTest {

  @Autowired
  MemberPersistenceAdapter adapter;

  @Autowired
  TermsAgreementJpaRepository termsAgreementRepository;

  private Member member(String loginId, String email, String nickname) {
    return new Member(null, loginId, "hash", email, nickname, null);
  }

  @Test
  void 회원과_동의_이력을_함께_저장한다() {
    Member saved = adapter.save(member("user1", "a@b.com", "nick"), Set.of(1L, 2L));

    assertThat(saved.id()).isNotNull();
    assertThat(termsAgreementRepository.findAll())
        .allSatisfy(agreement -> {
          assertThat(agreement.getMemberId()).isEqualTo(saved.id());
          assertThat(agreement.getCreatedAt()).isNotNull();
        })
        .extracting(TermsAgreementJpaEntity::getTermsId).containsExactlyInAnyOrder(1L, 2L);
  }

  @Test
  void 쓰고_있는_값인지_확인한다() {
    adapter.save(member("user1", "a@b.com", "nick"), Set.of());

    assertThat(adapter.existsByLoginId("user1")).isTrue();
    assertThat(adapter.existsByEmail("a@b.com")).isTrue();
    assertThat(adapter.existsByNickname("nick")).isTrue();
    assertThat(adapter.existsByLoginId("user2")).isFalse();
    assertThat(adapter.existsByEmail("c@d.com")).isFalse();
    assertThat(adapter.existsByNickname("other")).isFalse();
  }

  @ParameterizedTest
  @CsvSource({"user1,c@d.com,other", "user2,a@b.com,other", "user2,c@d.com,nick"})
  void 유니크_제약을_어기면_도메인_예외로_변환한다(String loginId, String email, String nickname) {
    adapter.save(member("user1", "a@b.com", "nick"), Set.of());

    assertThatThrownBy(() -> adapter.save(member(loginId, email, nickname), Set.of()))
        .isInstanceOfSatisfying(DuplicateMemberException.class,
            e -> assertThat(e.field()).isEqualTo(Field.UNSPECIFIED));
  }
}
