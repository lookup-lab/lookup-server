package com.lookup.server.application.port.out.terms;

import com.lookup.server.domain.terms.Terms;
import java.util.List;

public interface TermsReader {

  List<Terms> findAllActive();
}
