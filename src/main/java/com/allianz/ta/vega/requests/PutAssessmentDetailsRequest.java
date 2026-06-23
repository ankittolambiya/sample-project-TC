package com.allianz.ta.vega.requests;

import static com.allianz.ta.vega.requests.TravelClaimsBaseRequest.Endpoints.ASSESSMENT_DETAILS_ASSESSMENT_ID;
import static io.restassured.RestAssured.given;

import com.allianz.ta.vega.verifications.PutAssessmentDetailsVerification;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PutAssessmentDetailsRequest extends TravelClaimsBaseRequest {
  PutAssessmentDetailsRequest() {
    super();
  }

  public PutAssessmentDetailsVerification putAssessmentDetails(
      String requestBody,
      String azClaimNumber,
      String assessmentDetailId,
      ContentType contentType) {
    Response response =
        given()
            .spec(requestSpecification)
            .contentType(contentType)
            .body(requestBody)
            .put(
                String.format(ASSESSMENT_DETAILS_ASSESSMENT_ID, azClaimNumber, assessmentDetailId));
    return new PutAssessmentDetailsVerification(response);
  }

  public PutAssessmentDetailsVerification putAssessmentDetails(
      String requestBody, String azClaimNumber, String assessmentDetailId) {
    return putAssessmentDetails(requestBody, azClaimNumber, assessmentDetailId, ContentType.JSON);
  }
}
