package com.lookup.server.adapter.in.web.terms;

import com.lookup.server.application.port.in.terms.TermsFinder;
import com.lookup.server.application.port.in.terms.TermsRegistrar;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/terms")
@RequiredArgsConstructor
class TermsController {

  private final TermsFinder termsFinder;
  private final TermsRegistrar termsRegistrar;

  @GetMapping
  List<TermsResponse> terms() {
    return termsFinder.findAll().stream().map(TermsResponse::from).toList();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  TermsResponse register(@Valid @RequestBody RegisterTermsRequest request) {
    return TermsResponse.from(termsRegistrar.register(request.toCommand()));
  }
}
