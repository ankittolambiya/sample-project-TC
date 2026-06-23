package com.allianz.ta.vega.verifications;

import static org.apache.http.HttpStatus.SC_ACCEPTED;

import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import io.restassured.response.Response;

public class DeleteDraftDocVerification
    extends ClaimsBasicVerification<DeleteDraftDocVerification> {

  public DeleteDraftDocVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_ACCEPTED) {
      deserializeToErrorResponseModel();
    }
  }

  public DeleteDraftDocVerification checkDocumentWasDeleted(String draftDocumentId) {
    new TravelClaimsApiProvider()
        .getDraftDocRequest()
        .getDraftDocDownloadLink(draftDocumentId)
        .is404WithErrorScheme();
    return this;
  }
}
