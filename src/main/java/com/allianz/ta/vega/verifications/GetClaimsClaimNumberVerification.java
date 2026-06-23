package com.allianz.ta.vega.verifications;

import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.ta.vega.models.abs.Claim;
import com.allianz.ta.vega.models.claims.get.claimNumber.response.ClaimStatusWithDate;
import com.allianz.ta.vega.models.claims.get.claimNumber.response.GetClaimsClaimNumberResponse;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.validators.ClaimNumberResponseValidator;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.Waiter;
import io.restassured.response.Response;
import java.time.Duration;
import java.util.concurrent.TimeoutException;
import lombok.extern.slf4j.Slf4j;
import org.testng.Assert;

@Slf4j
public class GetClaimsClaimNumberVerification
    extends ClaimsBasicVerification<GetClaimsClaimNumberVerification> {

  private static final String SCHEME_PATH_200 =
      "schemes/claims/get/claimNumber/200_response_scheme.json";

  private GetClaimsClaimNumberResponse responseModel;

  public GetClaimsClaimNumberVerification(Response response) {
    super(response, SCHEME_PATH_200);
    responseModel = JsonUtils.deserialize(getResponseBody(), GetClaimsClaimNumberResponse.class);
    if (responseModel == null || responseModel.getAzClaimNumber() == null) {
      deserializeToErrorResponseModel();
    }
  }

  public GetClaimsClaimNumberVerification checkClaimMatchesRequest(String requestJson) {
    String claimNumber = responseModel.getAzClaimNumber();
    String claimId =
        new com.allianz.ta.vega.requests.abs.TravelClaimsApiProvider()
            .getTravelClaimsAbsRequest()
            .getClaimByClaimNumber(claimNumber)
            .getClaimInfos()
            .get(0)
            .getClaim()
            .getSelf();

    Claim absClaim =
        new com.allianz.ta.vega.requests.abs.TravelClaimsApiProvider()
            .getTravelClaimsAbsRequest()
            .getClaimClaimByClaimId(claimId)
            .getClaim();

    new ClaimNumberResponseValidator(requestJson, absClaim, responseModel).verifyClaim();
    return this;
  }

  public GetClaimsClaimNumberVerification checkResponseModel(
      GetClaimsClaimNumberResponse expectedModel) {
    assertThat(responseModel).isEqualTo(expectedModel);
    return this;
  }

  public GetClaimsClaimNumberVerification checkClaimStatusWithWaiter(
      ClaimStatusWithDate claimStatus) {
    String claimNumber = responseModel.getAzClaimNumber();
    Waiter<GetClaimsClaimNumberVerification> waiter =
        new Waiter<GetClaimsClaimNumberVerification>()
            .poll(Duration.ofSeconds(10), 1000)
            .method(
                () ->
                    new TravelClaimsApiProvider()
                        .getClaimsRequest()
                        .getClaimsByClaimNumber(claimNumber))
            .until(response -> response.is200().responseModel.getClaimStatus().equals(claimStatus));
    try {
      waiter.execute();
    } catch (TimeoutException e) {
      log.info("Could not wait expected claim status");
      Assert.fail("Could not wait expected claim status");
    }
    return this;
  }

  public String getDocumentId() {
    return responseModel.getDocuments().get(0).getDocumentId();
  }

  public String getRecourseInfo() {
    return responseModel.getRecourseInfo();
  }

  public String getProductPackageName() {
    return responseModel.getProductPackage().name;
  }
}
