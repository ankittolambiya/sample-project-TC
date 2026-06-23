package com.allianz.ta.vega.requests;

import static com.allianz.ta.vega.requests.TravelClaimsBaseRequest.Endpoints.DOCUMENTS_DOCUMENT_TYPE;
import static io.restassured.RestAssured.given;

import com.allianz.ta.vega.verifications.DocumentTypeVerification;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class DocumentTypeRequest extends TravelClaimsBaseRequest {

  DocumentTypeRequest(String clientId, String clientSecret) {
    super(clientId, clientSecret);
  }

  DocumentTypeRequest() {
    super();
  }

  public DocumentTypeVerification postDocumentType(
      String azClaimNumber, String documentId, String body, ContentType contentType) {
    Response response =
        given()
            .spec(requestSpecification)
            .contentType(contentType)
            .body(body)
            .post(String.format(DOCUMENTS_DOCUMENT_TYPE, azClaimNumber, documentId));
    return new DocumentTypeVerification(response);
  }
}
