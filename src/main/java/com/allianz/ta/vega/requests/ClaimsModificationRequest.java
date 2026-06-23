package com.allianz.ta.vega.requests;

import com.allianz.requests.requestbuilders.PatchRequestBuilder;
import com.allianz.ta.vega.verifications.ClaimModificationVerification;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class ClaimsModificationRequest extends TravelClaimsBaseRequest {

  ClaimsModificationRequest() {
    super();
  }

  public ClaimModificationRequestBuilder patchBuilder() {
    return new ClaimModificationRequestBuilder();
  }

  private ClaimModificationVerification patchClaims(
      String contentType, String azClaimNumber, String body) {
    log.info("Making PATCH call to: {}", String.format(Endpoints.CLAIM_BY_NUMBER, azClaimNumber));
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .accept(defaultContentType)
            .header("Content-Type", contentType)
            .body(body)
            .patch(String.format(Endpoints.CLAIM_BY_NUMBER, azClaimNumber))
            .andReturn();
    return new ClaimModificationVerification(response);
  }

  public class ClaimModificationRequestBuilder
      extends PatchRequestBuilder<ClaimModificationRequestBuilder> {

    private String contentType = defaultContentType.toString();
    private String azClaimNumber;
    private String body = null;

    public ClaimModificationRequestBuilder azClaimNumber(String azClaimNumber) {
      this.azClaimNumber = azClaimNumber;
      return this;
    }

    public ClaimModificationRequestBuilder body(String body) {
      this.body = body;
      return this;
    }

    public ClaimModificationRequestBuilder contentType(String contentType) {
      this.contentType = contentType;
      return this;
    }

    @Override
    public ClaimModificationVerification performRequest() {
      return patchClaims(contentType, azClaimNumber, body == null ? prepareBody() : body);
    }
  }
}
