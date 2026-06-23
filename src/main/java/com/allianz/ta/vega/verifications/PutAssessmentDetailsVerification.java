package com.allianz.ta.vega.verifications;

import static org.apache.http.HttpStatus.SC_OK;

import com.allianz.ta.abs.requests.AbsApiProvider;
import com.allianz.ta.vega.models.assessmentdetails.put.PutAssessmentDetailsRequestModel;
import com.allianz.ta.vega.models.assessmentdetails.put.PutAssessmentDetailsResponseModel;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.BFIVerification;
import com.google.gson.JsonElement;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

public class PutAssessmentDetailsVerification
    extends BFIVerification<PutAssessmentDetailsVerification> {
  private static final String SCHEME_PATH_200 =
      "schemes/assessmentdetails/put/200_response_scheme.json";
  private final PutAssessmentDetailsResponseModel responseModel;

  public PutAssessmentDetailsVerification(Response response) {
    super(response, SCHEME_PATH_200);
    responseModel =
        JsonUtils.deserialize(getResponseBody(), PutAssessmentDetailsResponseModel.class);
    if (response.statusCode() != SC_OK) {
      deserializeToErrorResponseModel();
    }
  }

  public PutAssessmentDetailsVerification checkAssessmentDetailsResponseMatchesRequest(
      PutAssessmentDetailsRequestModel requestModel) {
    SoftAssertions softAssertion = new SoftAssertions();
    softAssertion.assertThat(requestModel.getStatus()).isEqualTo(responseModel.getStatus());
    softAssertion.assertThat(requestModel.getFeedback()).isEqualTo(responseModel.getFeedback());
    softAssertion.assertAll();
    return this;
  }

  private JsonElement getAssessmentDetailsObject(String azClaimNumber, String assessmentDetailId) {
    String claimId =
        new AbsApiProvider().getAbsContractsRequest().getClaimInfos(azClaimNumber).getClaimId();
    String claimDetails =
        new AbsApiProvider().getAbsContractsRequest().getClaims(claimId).getResponseBody();
    JsonElement assessmentDetailsObject =
        (JsonElement)
            JsonUtils.getFieldValueJsonPath(
                claimDetails,
                "$.extEntity.assessmentDetails[?(@.self == '" + assessmentDetailId + "')]");

    return assessmentDetailsObject.getAsJsonArray().get(0);
  }

  public PutAssessmentDetailsVerification checkAssessmentDetailsUpdatedInAbs(
      String azClaimNumber, String assessmentDetailId) {
    JsonElement assessmentDetailsObject =
        getAssessmentDetailsObject(azClaimNumber, assessmentDetailId);
    String absStatus =
        assessmentDetailsObject.getAsJsonObject().get("externalSystemStatus").getAsString();
    String absFeedback =
        assessmentDetailsObject.getAsJsonObject().get("externalSystemFeedback").getAsString();

    SoftAssertions softAssertion = new SoftAssertions();
    softAssertion.assertThat(absStatus).isEqualTo(responseModel.getStatus());
    softAssertion.assertThat(absFeedback).isEqualTo(responseModel.getFeedback());
    softAssertion.assertAll();
    return this;
  }
}
