package com.lookup.server.application.port.in.terms;

import com.lookup.server.domain.terms.Terms;
import java.util.List;

public interface TermsFinder {

  List<Terms> findAll();
}
