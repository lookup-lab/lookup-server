package com.lookup.server.adapter.in.web.terms;

import com.lookup.server.application.port.in.terms.TermsFinder;
import com.lookup.server.application.port.in.terms.TermsRegistrar;
import com.lookup.server.application.port.in.terms.TermsRemover;
import com.lookup.server.application.port.in.terms.TermsUpdater;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
  private final TermsUpdater termsUpdater;
  private final TermsRemover termsRemover;

  @GetMapping
  List<TermsResponse> terms() {
    return termsFinder.findAll().stream().map(TermsResponse::from).toList();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  TermsResponse register(@Valid @RequestBody RegisterTermsRequest request) {
    return TermsResponse.from(termsRegistrar.register(request.toCommand()));
  }

  @PutMapping("/{id}")
  TermsResponse update(@PathVariable Long id, @Valid @RequestBody UpdateTermsRequest request) {
    return TermsResponse.from(termsUpdater.update(request.toCommand(id)));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void remove(@PathVariable Long id) {
    termsRemover.remove(id);
  }
}
