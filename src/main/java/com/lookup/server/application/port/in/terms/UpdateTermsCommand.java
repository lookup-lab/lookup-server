package com.lookup.server.application.port.in.terms;

public record UpdateTermsCommand(Long id, String title, String content, boolean required) {}
