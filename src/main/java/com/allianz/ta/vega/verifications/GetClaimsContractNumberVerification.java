package com.allianz.ta.vega.verifications;

import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.ta.abs.constants.DataListId;
import com.allianz.ta.abs.model.datalist.ABSDataListResponseModel;
import com.allianz.ta.abs.requests.AbsApiProvider;
import com.allianz.ta.vega.models.abs.ClaimInfo;
import com.allianz.ta.vega.models.claims.get.contractNumber.response.GetClaimsContractNumberResponseModel;
import com.allianz.ta.vega.requests.abs.TravelClaimsApiProvider;
import com.allianz.ta.vega.utils.converters.ClaimInfosConverter;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.BFIVerification;
import com.google.gson.JsonSyntaxException;
import io.restassured.response.Response;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GetClaimsContractNumberVerification
    extends BFIVerification<GetClaimsContractNumberVerification> {

  private static final String SCHEME_PATH_200 =
      "schemes/claims/get/contractNumber/200_response_scheme.json";

  private GetClaimsContractNumberResponseModel[] responseModel;

  public GetClaimsContractNumberVerification(Response response) {
    super(response, SCHEME_PATH_200);
    try {
      responseModel =
          JsonUtils.deserialize(getResponseBody(), GetClaimsContractNumberResponseModel[].class);
      if (responseModel == null) {
        deserializeToErrorResponseModel();
      }
    } catch (JsonSyntaxException e) {
      deserializeToErrorResponseModel();
    }
  }

  public GetClaimsContractNumberVerification checkContractNumbers(
      String externalContractNumber, String contractNumber) {
    List<ClaimInfo> claimInfos =
        new TravelClaimsApiProvider()
            .getTravelClaimsAbsRequest()
            .getClaimInfos(externalContractNumber)
            .getClaimInfos();
    ABSDataListResponseModel dataList =
        new AbsApiProvider()
            .getAbsSharedRequest()
            .getDataLists(DataListId.CLASS_PRODUCT_TYPE.getId())
            .getDataList();
    ClaimInfosConverter converter = new ClaimInfosConverter();
    List<GetClaimsContractNumberResponseModel> expectedModels =
        converter.convertClaimInfosToClaimsResponse(claimInfos, contractNumber, dataList);
    assertThat(responseModel).containsExactlyInAnyOrderElementsOf(expectedModels);
    return this;
  }

  public GetClaimsContractNumberVerification checkAllClaimsMatchesContractNumber(
      String contractNumber) {
    List<String> contractNumbers =
        Arrays.stream(responseModel)
            .map(entry -> entry.contractNumber)
            .collect(Collectors.toList());
    assertThat(contractNumbers).allMatch(c -> c.equals(contractNumber));
    return this;
  }

  public GetClaimsContractNumberVerification checkIsEmpty() {
    checkIsEmpty(responseModel);
    return this;
  }

  public GetClaimsContractNumberVerification checkNotEmpty() {
    assertThat(responseModel).isNotEmpty();
    return this;
  }
}
