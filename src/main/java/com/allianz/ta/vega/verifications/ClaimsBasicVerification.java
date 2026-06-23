package com.allianz.ta.vega.verifications;

import static org.apache.http.HttpStatus.SC_NOT_FOUND;

import com.allianz.verifications.BFIVerification;
import io.restassured.response.Response;

public abstract class ClaimsBasicVerification<T extends BFIVerification>
    extends BFIVerification<T> {

  private static final String SCHEME_PATH_404 = "schemes/errors/404_error_scheme.json";

  public ClaimsBasicVerification(Response response) {
    super(response);
  }

  public ClaimsBasicVerification(Response response, String schemePath) {
    super(response, schemePath);
  }

  @Override
  public T is404WithErrorScheme() {
    checkResponseCodeIs(SC_NOT_FOUND);
    validateResponseScheme(SCHEME_PATH_404);
    return (T) this;
  }
}
