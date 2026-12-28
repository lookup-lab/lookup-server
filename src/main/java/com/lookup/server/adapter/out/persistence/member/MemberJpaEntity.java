package com.lookup.server.adapter.out.persistence.member;

import com.lookup.server.adapter.out.persistence.config.BaseTimeEntity;
import com.lookup.server.domain.member.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "member", uniqueConstraints = {
    @UniqueConstraint(name = "uk_member_login_id", columnNames = "login_id"),
    @UniqueConstraint(name = "uk_member_email", columnNames = "email"),
    @UniqueConstraint(name = "uk_member_nickname", columnNames = "nickname")})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberJpaEntity extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 20)
  private String loginId;

  @Column(nullable = false, length = 100)
  private String passwordHash;

  @Column(nullable = false, length = 254)
  private String email;

  @Column(nullable = false, length = 12)
  private String nickname;

  @Column(length = 100)
  private String profileImageKey;

  MemberJpaEntity(String loginId, String passwordHash, String email, String nickname,
      String profileImageKey) {
    this.loginId = loginId;
    this.passwordHash = passwordHash;
    this.email = email;
    this.nickname = nickname;
    this.profileImageKey = profileImageKey;
  }

  static MemberJpaEntity from(Member member) {
    return new MemberJpaEntity(member.loginId(), member.passwordHash(), member.email(),
        member.nickname(), member.profileImageKey());
  }

  Member toDomain() {
    return new Member(id, loginId, passwordHash, email, nickname, profileImageKey);
  }
}
