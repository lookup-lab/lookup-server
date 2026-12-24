package com.lookup.server.application.port.in.terms;

public record RegisterTermsCommand(String code, String title, String content, boolean required) {}
