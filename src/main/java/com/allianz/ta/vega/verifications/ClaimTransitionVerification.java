package com.allianz.ta.vega.verifications;

import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE020;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.CR_CLAIM_ALREADY_PROCESSED;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_REQUIRED_DOCUMENTS_MUST_BE_ATTACHED;
import static com.allianz.utils.builders.ErrorBuilder.error;
import static org.apache.http.HttpStatus.SC_ACCEPTED;

import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.Waiter;
import io.restassured.response.Response;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeoutException;
import org.assertj.core.api.SoftAssertions;
import org.testng.Assert;

public class ClaimTransitionVerification
    extends ClaimsBasicVerification<ClaimTransitionVerification> {

  public ClaimTransitionVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_ACCEPTED) {
      deserializeToErrorResponseModel();
    }
  }

  public void checkErrorWhenTransitingAlreadyProcessingClaim(String claimNumber) {
    Waiter<ClaimTransitionVerification> waiter =
        new Waiter<ClaimTransitionVerification>()
            .poll(Duration.ofSeconds(10), 2000)
            .method(
                () ->
                    new TravelClaimsApiProvider()
                        .getClaimTransitionRequest()
                        .claimTransitionBuilder(claimNumber)
                        .performRequest())
            .until(
                response -> {
                  try {
                    response
                        .is409WithErrorScheme()
                        .consistOfError(error(CE020).conflictReason(CR_CLAIM_ALREADY_PROCESSED));
                    return true;
                  } catch (AssertionError e) {
                    return false;
                  }
                });
    try {
      waiter.execute();
    } catch (TimeoutException e) {
      Assert.fail("Did not receive the expected error: " + CR_CLAIM_ALREADY_PROCESSED);
    }
  }

  public ClaimTransitionVerification checkRequiredDocumentTypesMustBeAttachedRule(
      List<String> requiredDocumentTypes) {
    String[] fullValidationRule = this.errorResponseModel.errors.get(0).validationRule.split(": ");
    String validationRule = fullValidationRule[0];
    List<String> documentTypes = Arrays.asList(fullValidationRule[1].split(", "));

    SoftAssertions softAssertions = new SoftAssertions();
    softAssertions
        .assertThat(this.errorResponseModel.errors.get(0).errorCode)
        .isEqualTo(CE005.getCode());
    softAssertions.assertThat(validationRule).isEqualTo(VR_REQUIRED_DOCUMENTS_MUST_BE_ATTACHED);
    softAssertions
        .assertThat(documentTypes)
        .containsExactlyInAnyOrderElementsOf(requiredDocumentTypes);
    softAssertions.assertAll();
    return this;
  }
}
