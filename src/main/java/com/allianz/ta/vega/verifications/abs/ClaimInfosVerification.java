package com.allianz.ta.vega.verifications.abs;

import com.allianz.ta.vega.models.abs.ClaimInfo;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.ApiVerification;
import io.restassured.response.Response;
import java.util.List;

public class ClaimInfosVerification extends ApiVerification<ClaimInfosVerification> {

  private ClaimInfo[] claimInfos;

  public ClaimInfosVerification(Response response) {
    super(response);
    claimInfos = JsonUtils.deserialize(getResponseBody(), ClaimInfo[].class);
    checkUnexpectedErrorCodes();
  }

  public List<ClaimInfo> getClaimInfos() {
    return List.of(claimInfos);
  }
}
