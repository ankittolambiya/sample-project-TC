package com.allianz.ta.vega.verifications;

import static org.apache.http.HttpStatus.*;

import io.restassured.response.Response;

public class PostCommunicationVerification
    extends ClaimsBasicVerification<PostCommunicationVerification> {

  public PostCommunicationVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_NO_CONTENT) {
      deserializeToErrorResponseModel();
    }
  }
}
