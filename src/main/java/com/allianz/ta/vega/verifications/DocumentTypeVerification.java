package com.allianz.ta.vega.verifications;

import static org.apache.http.HttpStatus.SC_NO_CONTENT;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import io.restassured.response.Response;

public class DocumentTypeVerification extends ClaimsBasicVerification<DocumentTypeVerification> {
  public DocumentTypeVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_NO_CONTENT) {
      deserializeToErrorResponseModel();
    }
  }

  public DocumentTypeVerification checkDocumentTypeUpdated(
      String azClaimNumber, String documentType) {
    GetClaimsClaimNumberVerification response =
        new TravelClaimsApiProvider().getClaimsRequest().getClaimsByClaimNumber(azClaimNumber);
    assertThat(response.getFieldJsonPath("$.documents[0].documentType")).isEqualTo(documentType);
    assertThat(response.getFieldJsonPath("$.documents[0].deliveryMethod")).isEqualTo("AI");
    return this;
  }
}
