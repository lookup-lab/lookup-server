package com.lookup.server.adapter.in.web.terms;

import com.lookup.server.application.port.in.terms.UpdateTermsCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record UpdateTermsRequest(
    @NotBlank @Size(max = 100) String title,
    @NotBlank @Size(max = 10000) String content,
    @NotNull Boolean required) {

  UpdateTermsCommand toCommand(Long id) {
    return new UpdateTermsCommand(id, title, content, required);
  }
}
