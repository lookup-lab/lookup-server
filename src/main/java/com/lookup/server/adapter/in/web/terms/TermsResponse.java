package com.lookup.server.adapter.in.web.terms;

import com.lookup.server.domain.terms.Terms;

record TermsResponse(Long id, String code, int version, String title, String content,
    boolean required) {

  static TermsResponse from(Terms terms) {
    return new TermsResponse(terms.id(), terms.code(), terms.version(), terms.title(),
        terms.content(), terms.required());
  }
}
