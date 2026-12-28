package com.lookup.server.adapter.out.persistence.member;

import com.lookup.server.adapter.out.persistence.config.BaseTimeEntity;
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

/** 약관 동의 이력. createdAt이 동의 시각이다. */
@Entity
@Table(name = "member_terms_agreement", uniqueConstraints =
    @UniqueConstraint(name = "uk_member_terms_agreement", columnNames = {"member_id", "terms_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TermsAgreementJpaEntity extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long memberId;

  @Column(nullable = false)
  private Long termsId;

  TermsAgreementJpaEntity(Long memberId, Long termsId) {
    this.memberId = memberId;
    this.termsId = termsId;
  }
}
