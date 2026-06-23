package com.allianz.ta.vega.requests;

import static com.allianz.ta.vega.data.constants.PostClaimTransitionParameters.IS_REIMBURSEMENT_FEE_CHANGE;

import com.allianz.requests.requestbuilders.RequestBuilder;
import com.allianz.ta.vega.verifications.ClaimTransitionVerification;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ClaimTransitionRequest extends TravelClaimsBaseRequest {

  ClaimTransitionRequest() {
    super();
  }

  public ClaimTransitionBuilder claimTransitionBuilder(String claimNumber) {
    return new ClaimTransitionBuilder(claimNumber);
  }

  private ClaimTransitionVerification postClaimTransition(
      String claimNumber, Map<String, Object> params) {
    log.info("POST Transition call for claim {}", claimNumber);

    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .queryParams(params)
            .post(String.format(Endpoints.TRANSITION, claimNumber))
            .andReturn();

    return new ClaimTransitionVerification(response);
  }

  public class ClaimTransitionBuilder extends RequestBuilder {
    private final String claimNumber;

    public ClaimTransitionBuilder(String claimNumber) {
      this.claimNumber = claimNumber;
    }

    public ClaimTransitionBuilder isReimbursementFeeChange(boolean value) {
      addQueryParameter(IS_REIMBURSEMENT_FEE_CHANGE, value);
      return this;
    }

    @Override
    public ClaimTransitionVerification performRequest() {
      return postClaimTransition(claimNumber, getQueryParameters());
    }
  }
}
