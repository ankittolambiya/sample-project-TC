package com.allianz.ta.vega.verifications;

import static org.apache.http.HttpStatus.SC_ACCEPTED;

import io.restassured.response.Response;

public class PostScheduledTasksVerification
    extends ClaimsBasicVerification<PostScheduledTasksVerification> {

  public PostScheduledTasksVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_ACCEPTED) {
      deserializeToErrorResponseModel();
    }
  }
}
