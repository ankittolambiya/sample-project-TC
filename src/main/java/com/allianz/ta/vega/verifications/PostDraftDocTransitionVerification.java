package com.allianz.ta.vega.verifications;

import static org.apache.http.HttpStatus.SC_ACCEPTED;

import io.restassured.response.Response;

public class PostDraftDocTransitionVerification
    extends ClaimsBasicVerification<PostDraftDocTransitionVerification> {

  public PostDraftDocTransitionVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_ACCEPTED) {
      deserializeToErrorResponseModel();
    }
  }
}
