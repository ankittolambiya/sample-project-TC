package com.allianz.ta.vega.requests.abs;

import com.allianz.requests.services.backends.BaseApigeeRequest;
import com.allianz.ta.vega.verifications.abs.ClaimInfosVerification;
import com.allianz.ta.vega.verifications.abs.ClaimVerification;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TravelClaimsABSRequest extends BaseApigeeRequest {

  private static TravelClaimsABSRequest api;

  private TravelClaimsABSRequest(String clientIdProperty, String clientIdSecretProperty) {
    super(clientIdProperty, clientIdSecretProperty);
  }

  static TravelClaimsABSRequest getApi(String clientIdProperty, String clientIdSecretProperty) {
    if (api == null) {
      api = new TravelClaimsABSRequest(clientIdProperty, clientIdSecretProperty);
    }
    return api;
  }

  public ClaimInfosVerification getClaimInfos(String contractNumber) {
    log.info("Get claim info by contract number - '{}'", contractNumber);
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .queryParam("externalContractNumber", contractNumber)
            .queryParam("hasContractNumber", "true")
            .queryParam("resolve", "claim")
            .queryParam("resolve", "paymentTransaction")
            .get(Endpoints.CLAIM_INFOS)
            .then()
            .extract()
            .response();
    return new ClaimInfosVerification(response);
  }

  public ClaimInfosVerification getClaimByClaimNumber(String claimNumber) {
    log.info("Get claim by claim number - '{}'", claimNumber);
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .queryParam("claimNumber", claimNumber)
            .queryParam("resolve", "claim")
            .get(Endpoints.CLAIM_INFOS)
            .then()
            .extract()
            .response();
    return new ClaimInfosVerification((response));
  }

  public ClaimVerification getClaimClaimByClaimId(String claimId) {
    log.info("Get claim info by claim id - '{}'", claimId);
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .queryParam("claims", claimId)
            .queryParam("resolve", "parties")
            .queryParam("resolve", "claim.contract")
            .queryParam("resolve", "parties.roles.claimRole")
            .get(Endpoints.CLAIMS + "/" + claimId)
            .then()
            .extract()
            .response();
    return new ClaimVerification(response);
  }

  static class Endpoints {

    private static final String TRAVEL_RESOURCE_PATH = "/Travel/cisl2";
    static final String CLAIM_INFOS = TRAVEL_RESOURCE_PATH + "/claiminfos";
    static final String CLAIMS = TRAVEL_RESOURCE_PATH + "/claims";

    private Endpoints() {}
  }
}
