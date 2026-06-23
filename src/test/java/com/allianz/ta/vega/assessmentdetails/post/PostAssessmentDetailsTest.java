package com.allianz.ta.vega.assessmentdetails.post;

import com.allianz.ta.vega.data.PostAssessmentDetailsData;
import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.models.assessmentdetails.post.PostAssessmentDetailsRequestModel;
import com.allianz.ta.vega.requests.PostAssessmentDetailsRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.JsonUtils;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

public class PostAssessmentDetailsTest {
  private final PostAssessmentDetailsRequest api =
      new TravelClaimsApiProvider().getPostAssessmentDetailsRequest();
  private final TravelClaimsClaimsRequest claimsApi =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final TCCSteps tccSteps = new TCCSteps();

  private String azClaimNumber;

  @BeforeTest
  public void createTestClaim() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(ContractCategory.ICS);
    tccSteps.prepareDataInDB(requestBody);
    azClaimNumber = claimsApi.postClaims(requestBody).getClaimNumber();
  }

  @Test(description = "Create claim assessment details")
  public void createClaimAssessmentDetails() {
    PostAssessmentDetailsRequestModel requestModel = PostAssessmentDetailsData.getRequestModel();
    String requestBody = JsonUtils.serialize(requestModel);

    api.postAssessmentDetails(requestBody, azClaimNumber)
        .is201WithSuccessScheme()
        .checkAssessmentDetailsResponseMatchesRequest(requestModel)
        .checkLocationHeader()
        .checkAssessmentDetailsCreatedInAbs(azClaimNumber);
  }

  @AfterTest(alwaysRun = true)
  public void deleteSteps() {
    tccSteps.clearDataInDB();
  }
}
