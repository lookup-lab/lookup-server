package com.lookup.server.domain.terms;

public record Terms(Long id, String code, int version, String title, String content, boolean required) {}
