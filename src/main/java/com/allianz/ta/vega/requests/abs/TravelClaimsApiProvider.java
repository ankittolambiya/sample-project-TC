package com.allianz.ta.vega.requests.abs;

import com.allianz.ta.abs.requests.AbsApiProvider;

public class TravelClaimsApiProvider extends AbsApiProvider {

  private static final String CLIENT_ID_PROPERTY_NAME = "apigee_client_id";
  private static final String CLIENT_SECRET_PROPERTY_NAME = "apigee_client_secret";

  public TravelClaimsABSRequest getTravelClaimsAbsRequest() {
    return TravelClaimsABSRequest.getApi(CLIENT_ID_PROPERTY_NAME, CLIENT_SECRET_PROPERTY_NAME);
  }
}
