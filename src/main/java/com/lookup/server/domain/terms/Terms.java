package com.lookup.server.domain.terms;

public record Terms(Long id, String code, int version, String title, String content, boolean required) {

  /** 식별 정보(id, code, version)는 유지하고 내용만 교체한다. */
  public Terms update(String title, String content, boolean required) {
    return new Terms(id, code, version, title, content, required);
  }
}
