package com.allianz.ta.vega.verifications;

import static org.apache.http.HttpStatus.SC_ACCEPTED;

import io.restassured.response.Response;

public class PostNotesVerification extends ClaimsBasicVerification<PostNotesVerification> {

  public PostNotesVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_ACCEPTED) {
      deserializeToErrorResponseModel();
    }
  }
}
