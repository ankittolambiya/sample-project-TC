package com.allianz.ta.vega.communication;

import static com.allianz.ta.vega.data.PostCommunicationData.UK_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.utils.JsonUtils.getFieldValueJsonPath;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.requests.CommunicationRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.StringUtils;
import java.util.stream.IntStream;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PostCommunicationTest {
  private final CommunicationRequest api = new TravelClaimsApiProvider().getCommunicationRequest();
  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private TCCSteps tccSteps;
  private String azClaimNumber;
  private String recipientId;

  @BeforeMethod
  public void prepareDataInDB() {
    tccSteps = new TCCSteps();
    String claimRequest = PostClaimsData.getRequestBodyAllFields(ICS);
    tccSteps.prepareDataInDB(claimRequest);
    azClaimNumber = apiClaims.postClaims(claimRequest).checkClaimIsCreated().getClaimNumber();
    recipientId = (String) getFieldValueJsonPath(claimRequest, "$.involvedPersons[0].personId");
  }

  @Test(
      description =
          "Create a new communication with the claimant with async default value (true) and with additional documents")
  public void postCommunicationForClaimAsyncDefaultAndAdditionalDocuments() {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .recipientId(recipientId)
        .additionalDocuments(StringUtils.generateRandomString(5))
        .performRequest()
        .is204NoBody();
  }

  @Test(
      description =
          "Create a new communication with the claimant with async = true and with additional documents")
  public void postCommunicationForClaimAsyncTrue() {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .recipientId(recipientId)
        .additionalDocuments(IntStream.range(0, 2).mapToObj(i -> "doc" + i).toArray(String[]::new))
        .async("true")
        .performRequest()
        .is204NoBody();
  }

  @Test(
      description =
          "Create a new communication with the claimant with async = false and with additional documents")
  public void postCommunicationForClaimAsyncFalse() {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .additionalDocuments(StringUtils.generateRandomString(5))
        .async("false")
        .performRequest()
        .is204NoBody();
  }

  @Test(description = "Create a new communication with the claimant UK tenant without recipientId")
  public void postCommunicationForUKTenantWithoutRecipientId() {
    api.builder().azClaimNumber(UK_CLAIM_NUMBER).performRequest().is204NoBody();
  }

  @AfterMethod(alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
