package com.allianz.ta.vega.requests;

import static com.allianz.ta.vega.data.constants.GetClaimsParameters.BP_CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.GetClaimsParameters.CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.GetClaimsParameters.CONTRACT_NUMBER_TYPE;
import static com.allianz.ta.vega.data.constants.GetClaimsParameters.CUSTOMER_ID;
import static com.allianz.ta.vega.data.constants.GetClaimsParameters.X_CONTEXT_ID_HEADER;

import com.allianz.requests.requestbuilders.RequestBuilder;
import com.allianz.ta.vega.verifications.GetClaimsClaimNumberVerification;
import com.allianz.ta.vega.verifications.GetClaimsContractNumberVerification;
import com.allianz.ta.vega.verifications.PostClaimsVerification;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class TravelClaimsClaimsRequest extends TravelClaimsBaseRequest {

  public TravelClaimsClaimsRequest() {
    super();
  }

  public PostClaimsVerification postClaims(String jsonBody) {
    Response response = post(Endpoints.CLAIMS, jsonBody);
    return new PostClaimsVerification(response);
  }

  public PostClaimsVerification postClaimsUnsupportedContentType(String jsonBody) {
    Response response = post(Endpoints.CLAIMS, jsonBody, defaultContentType, ContentType.TEXT);
    return new PostClaimsVerification(response);
  }

  public GetClaimsBuilder claimsBuilder() {
    return new GetClaimsBuilder();
  }

  private GetClaimsContractNumberVerification getClaimsByContractNumber(
      Map<String, Object> headers, Map<String, Object> queryParams) {
    Response response = get(Endpoints.CLAIMS, headers, queryParams);
    return new GetClaimsContractNumberVerification(response);
  }

  public GetClaimsClaimNumberVerification getClaimsByClaimNumber(String claimNumber) {
    Response response = get(String.format(Endpoints.CLAIM_BY_NUMBER, claimNumber));
    return new GetClaimsClaimNumberVerification(response);
  }

  public class GetClaimsBuilder extends RequestBuilder {

    public GetClaimsBuilder xContextId(String xContentId) {
      addHeader(X_CONTEXT_ID_HEADER, xContentId);
      return this;
    }

    public GetClaimsBuilder contractNumber(String contractNumber) {
      addQueryParameter(CONTRACT_NUMBER, contractNumber);
      return this;
    }

    public GetClaimsBuilder bpContractNumber(String bpContractNumber) {
      addQueryParameter(BP_CONTRACT_NUMBER, bpContractNumber);
      return this;
    }

    public GetClaimsBuilder contractNumberType(String contractNumberType) {
      addQueryParameter(CONTRACT_NUMBER_TYPE, contractNumberType);
      return this;
    }

    public GetClaimsBuilder customerId(String customerId) {
      addQueryParameter(CUSTOMER_ID, customerId);
      return this;
    }

    @Override
    public GetClaimsContractNumberVerification performRequest() {
      return getClaimsByContractNumber(getHeaders(), getQueryParameters());
    }
  }
}
