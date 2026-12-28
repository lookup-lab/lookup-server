package com.lookup.server.application.service.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.lookup.server.application.port.in.member.RegisterMemberCommand;
import com.lookup.server.application.port.in.terms.TermsSummary;
import com.lookup.server.application.port.in.terms.TermsSummaryFinder;
import com.lookup.server.application.port.out.member.MemberReader;
import com.lookup.server.application.port.out.member.MemberRepository;
import com.lookup.server.application.port.out.member.PasswordEncoder;
import com.lookup.server.application.port.out.member.ProfileImageStorage;
import com.lookup.server.domain.member.DuplicateMemberException;
import com.lookup.server.domain.member.DuplicateMemberException.Field;
import com.lookup.server.domain.member.InvalidTermsException;
import com.lookup.server.domain.member.Member;
import com.lookup.server.domain.member.RequiredTermsNotAgreedException;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MemberRegistrationServiceTest {

  private static final byte[] IMAGE = {1};

  @Mock
  MemberReader memberReader;

  @Mock
  MemberRepository memberRepository;

  @Mock
  TermsSummaryFinder termsSummaryFinder;

  @Mock
  PasswordEncoder passwordEncoder;

  @Mock
  ProfileImageStorage profileImageStorage;

  @InjectMocks
  MemberRegistrationService service;

  private RegisterMemberCommand command(Set<Long> agreedTermsIds, byte[] image) {
    return new RegisterMemberCommand("lookup", "raw", "a@b.com", "nick", agreedTermsIds, image);
  }

  /** 1번은 필수, 2번은 선택 약관이다. */
  private void givenActiveTerms() {
    given(termsSummaryFinder.findAllSummaries())
        .willReturn(List.of(new TermsSummary(1L, true), new TermsSummary(2L, false)));
  }

  private void assertDuplicated(Field field) {
    assertThatThrownBy(() -> service.register(command(Set.of(1L), IMAGE)))
        .isInstanceOfSatisfying(DuplicateMemberException.class,
            e -> assertThat(e.field()).isEqualTo(field));
    verifyNoInteractions(passwordEncoder, profileImageStorage, memberRepository);
  }

  @Test
  void 비밀번호는_해시로_바꿔_동의_이력과_함께_저장한다() {
    givenActiveTerms();
    given(passwordEncoder.encode("raw")).willReturn("hash");
    given(profileImageStorage.store(IMAGE)).willReturn("key.png");
    Member saved = new Member(1L, "lookup", "hash", "a@b.com", "nick", "key.png");
    given(memberRepository.save(new Member(null, "lookup", "hash", "a@b.com", "nick", "key.png"),
        Set.of(1L))).willReturn(saved);

    assertThat(service.register(command(Set.of(1L), IMAGE))).isEqualTo(saved);
  }

  @Test
  void 사진이_없으면_저장소를_쓰지_않는다() {
    givenActiveTerms();
    given(passwordEncoder.encode("raw")).willReturn("hash");

    service.register(command(Set.of(1L, 2L), null));

    verify(memberRepository)
        .save(new Member(null, "lookup", "hash", "a@b.com", "nick", null), Set.of(1L, 2L));
    verifyNoInteractions(profileImageStorage);
  }

  @Test
  void 아이디가_중복이면_거부한다() {
    given(memberReader.existsByLoginId("lookup")).willReturn(true);
    assertDuplicated(Field.LOGIN_ID);
  }

  @Test
  void 닉네임이_중복이면_거부한다() {
    given(memberReader.existsByNickname("nick")).willReturn(true);
    assertDuplicated(Field.NICKNAME);
  }

  @Test
  void 이메일이_중복이면_거부한다() {
    given(memberReader.existsByEmail("a@b.com")).willReturn(true);
    assertDuplicated(Field.EMAIL);
  }

  @Test
  void 필수_약관_동의가_빠지면_거부한다() {
    givenActiveTerms();

    assertThatThrownBy(() -> service.register(command(Set.of(2L), IMAGE)))
        .isInstanceOf(RequiredTermsNotAgreedException.class);
    verifyNoInteractions(passwordEncoder, profileImageStorage, memberRepository);
  }

  @Test
  void 활성이_아닌_약관에_동의하면_거부한다() {
    givenActiveTerms();

    assertThatThrownBy(() -> service.register(command(Set.of(1L, 99L), IMAGE)))
        .isInstanceOf(InvalidTermsException.class);
    verifyNoInteractions(passwordEncoder, profileImageStorage, memberRepository);
  }

  @Test
  void 회원_저장에_실패하면_사진을_지우고_원래_예외를_던진다() {
    givenActiveTerms();
    given(profileImageStorage.store(IMAGE)).willReturn("key.png");
    DuplicateMemberException failure = new DuplicateMemberException(new RuntimeException());
    given(memberRepository.save(any(), any())).willThrow(failure);
    willThrow(new IllegalStateException()).given(profileImageStorage).delete("key.png");

    assertThatThrownBy(() -> service.register(command(Set.of(1L), IMAGE))).isSameAs(failure);

    verify(profileImageStorage).delete("key.png");
  }
}
