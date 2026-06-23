package com.allianz.ta.vega.verifications;

import static com.allianz.ta.vega.data.constants.ClaimModPatchPath.PRODUCT_PACKAGE_NAME;
import static com.allianz.ta.vega.data.constants.ClaimModPatchPath.RECOURSE_INFO;
import static org.apache.http.HttpStatus.SC_ACCEPTED;
import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import io.restassured.response.Response;
import org.testng.Assert;

public class ClaimModificationVerification
    extends ClaimsBasicVerification<ClaimModificationVerification> {

  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();

  public ClaimModificationVerification(Response response) {
    super(response);
    if (response.statusCode() != SC_ACCEPTED) {
      deserializeToErrorResponseModel();
    }
  }

  public ClaimModificationVerification checkChangesApplied(
      String azClaimNumber, JsonPatchRequestModel model) {
    String actualValue = null;
    GetClaimsClaimNumberVerification response = apiClaims.getClaimsByClaimNumber(azClaimNumber);
    if (model.path == RECOURSE_INFO.getPath()) {
      actualValue = response.getRecourseInfo();
    } else if (model.path == PRODUCT_PACKAGE_NAME.getPath()) {
      actualValue = response.getProductPackageName();
    } else {
      Assert.fail("Unknown value of 'path': " + model.path);
    }
    assertThat(actualValue).isEqualTo(model.value.toString());
    return this;
  }
}
