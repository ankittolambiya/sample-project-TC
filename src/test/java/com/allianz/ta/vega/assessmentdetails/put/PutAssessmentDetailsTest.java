package com.allianz.ta.vega.assessmentdetails.put;

import static com.allianz.ta.vega.data.PutAssessmentDetailsData.VALID_AZ_CLAIM_NUMBER;

import com.allianz.ta.vega.data.PutAssessmentDetailsData;
import com.allianz.ta.vega.models.assessmentdetails.put.PutAssessmentDetailsRequestModel;
import com.allianz.ta.vega.requests.PutAssessmentDetailsRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.JsonUtils;
import org.testng.annotations.Test;

public class PutAssessmentDetailsTest {
  private final PutAssessmentDetailsRequest api =
      new TravelClaimsApiProvider().getPutAssessmentDetailsRequest();
  private final String assessmentDetailId =
      PutAssessmentDetailsData.getAssessmentDetailsId(VALID_AZ_CLAIM_NUMBER);

  @Test(description = "Update claim assessment details")
  public void putAssessmentDetailsTest() {
    PutAssessmentDetailsRequestModel requestModel = PutAssessmentDetailsData.getRequestModel();
    String requestBody = JsonUtils.serialize(requestModel);

    api.putAssessmentDetails(requestBody, VALID_AZ_CLAIM_NUMBER, assessmentDetailId)
        .is200WithSuccessScheme()
        .checkAssessmentDetailsResponseMatchesRequest(requestModel)
        .checkAssessmentDetailsUpdatedInAbs(VALID_AZ_CLAIM_NUMBER, assessmentDetailId);
  }
}
