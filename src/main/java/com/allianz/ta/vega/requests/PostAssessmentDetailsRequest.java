package com.allianz.ta.vega.requests;

import static com.allianz.ta.vega.requests.TravelClaimsBaseRequest.Endpoints.ASSESSMENT_DETAILS;
import static io.restassured.RestAssured.given;

import com.allianz.ta.vega.verifications.PostAssessmentDetailsVerification;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PostAssessmentDetailsRequest extends TravelClaimsBaseRequest {
  PostAssessmentDetailsRequest() {
    super();
  }

  public PostAssessmentDetailsVerification postAssessmentDetails(
      String requestBody, String azClaimNumber, ContentType contentType) {
    Response response =
        given()
            .spec(requestSpecification)
            .contentType(contentType)
            .body(requestBody)
            .post(String.format(ASSESSMENT_DETAILS, azClaimNumber));
    return new PostAssessmentDetailsVerification(response);
  }

  public PostAssessmentDetailsVerification postAssessmentDetails(
      String requestBody, String azClaimNumber) {
    return postAssessmentDetails(requestBody, azClaimNumber, ContentType.JSON);
  }
}
