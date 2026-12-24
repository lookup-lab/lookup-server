package com.lookup.server.adapter.in.web.terms;

import com.lookup.server.application.port.in.terms.RegisterTermsCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record RegisterTermsRequest(
    @NotBlank @Size(max = 40) @Pattern(regexp = "^[A-Z0-9_]+$") String code,
    @NotBlank @Size(max = 100) String title,
    @NotBlank @Size(max = 10000) String content,
    @NotNull Boolean required) {

  RegisterTermsCommand toCommand() {
    return new RegisterTermsCommand(code, title, content, required);
  }
}
