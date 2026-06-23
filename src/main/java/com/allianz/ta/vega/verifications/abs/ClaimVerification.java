package com.allianz.ta.vega.verifications.abs;

import com.allianz.ta.vega.models.abs.Claim;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.ApiVerification;
import io.restassured.response.Response;
import lombok.Getter;

@Getter
public class ClaimVerification extends ApiVerification<ClaimVerification> {
  private Claim claim;

  public ClaimVerification(Response response) {
    super(response);
    claim = JsonUtils.deserialize(getResponseBody(), Claim.class);
    checkUnexpectedErrorCodes();
  }
}
