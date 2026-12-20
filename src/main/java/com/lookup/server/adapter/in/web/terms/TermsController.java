package com.lookup.server.adapter.in.web.terms;

import com.lookup.server.application.port.in.terms.TermsFinder;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/terms")
@RequiredArgsConstructor
class TermsController {

  private final TermsFinder termsFinder;

  @GetMapping
  List<TermsResponse> terms() {
    return termsFinder.findAll().stream().map(TermsResponse::from).toList();
  }
}
