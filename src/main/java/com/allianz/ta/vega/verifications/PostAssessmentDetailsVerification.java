package com.allianz.ta.vega.verifications;

import static com.allianz.ta.vega.data.PostAssessmentDetailsData.LOCATION_HEADER_PATTERN;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.ta.abs.requests.AbsApiProvider;
import com.allianz.ta.vega.models.assessmentdetails.post.PostAssessmentDetailsRequestModel;
import com.allianz.ta.vega.models.assessmentdetails.post.PostAssessmentDetailsResponseModel;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.BFIVerification;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

public class PostAssessmentDetailsVerification
    extends BFIVerification<PostAssessmentDetailsVerification> {
  private static final String SCHEME_PATH_201 =
      "schemes/assessmentdetails/post/201_response_scheme.json";
  private final PostAssessmentDetailsResponseModel responseModel;

  public PostAssessmentDetailsVerification(Response response) {
    super(response, SCHEME_PATH_201);
    responseModel =
        JsonUtils.deserialize(getResponseBody(), PostAssessmentDetailsResponseModel.class);
    if (response.statusCode() != SC_CREATED) {
      deserializeToErrorResponseModel();
    }
  }

  public PostAssessmentDetailsVerification checkAssessmentDetailsResponseMatchesRequest(
      PostAssessmentDetailsRequestModel requestModel) {
    SoftAssertions softAssertion = new SoftAssertions();
    softAssertion.assertThat(requestModel.getStatus()).isEqualTo(responseModel.getStatus());
    softAssertion.assertThat(requestModel.getFeedback()).isEqualTo(responseModel.getFeedback());
    softAssertion.assertAll();
    return this;
  }

  public PostAssessmentDetailsVerification checkLocationHeader() {
    String locationHeader = getResponse().getHeader("location");
    assertThat(locationHeader)
        .isEqualTo(String.format(LOCATION_HEADER_PATTERN, responseModel.getAssessmentDetailId()));
    return this;
  }

  public PostAssessmentDetailsVerification checkAssessmentDetailsCreatedInAbs(
      String azClaimNumber) {
    String claimId =
        new AbsApiProvider().getAbsContractsRequest().getClaimInfos(azClaimNumber).getClaimId();
    String claimDetails =
        new AbsApiProvider().getAbsContractsRequest().getClaims(claimId).getResponseBody();

    String absStatus =
        JsonUtils.getFieldValueJsonPath(
                claimDetails, "$.extEntity.assessmentDetails[0].externalSystemStatus")
            .toString();
    String absFeedback =
        JsonUtils.getFieldValueJsonPath(
                claimDetails, "$.extEntity.assessmentDetails[0].externalSystemFeedback")
            .toString();

    SoftAssertions softAssertion = new SoftAssertions();
    softAssertion.assertThat(absStatus).isEqualTo(responseModel.getStatus());
    softAssertion.assertThat(absFeedback).isEqualTo(responseModel.getFeedback());
    softAssertion.assertAll();
    return this;
  }
}
