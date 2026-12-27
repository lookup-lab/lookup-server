package com.lookup.server.adapter.out.persistence.terms;

import com.lookup.server.adapter.out.persistence.config.BaseEntity;
import com.lookup.server.domain.terms.Terms;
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
@Table(name = "terms", uniqueConstraints =
    @UniqueConstraint(name = "uk_terms_code_version", columnNames = {"code", "version"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TermsJpaEntity extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 40)
  private String code;

  @Column(nullable = false)
  private int version;

  @Column(nullable = false, length = 100)
  private String title;

  @Column(nullable = false, length = 10000)
  private String content;

  @Column(nullable = false)
  private boolean required;

  @Column(nullable = false)
  private boolean active;

  TermsJpaEntity(String code, int version, String title, String content, boolean required) {
    this.code = code;
    this.version = version;
    this.title = title;
    this.content = content;
    this.required = required;
    this.active = true;
  }

  static TermsJpaEntity from(Terms terms) {
    return new TermsJpaEntity(terms.code(), terms.version(), terms.title(), terms.content(),
        terms.required());
  }

  void update(String title, String content, boolean required) {
    this.title = title;
    this.content = content;
    this.required = required;
  }

  void deactivate() {
    this.active = false;
  }

  Terms toDomain() {
    return new Terms(id, code, version, title, content, required);
  }
}
