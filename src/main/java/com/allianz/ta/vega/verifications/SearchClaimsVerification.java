package com.allianz.ta.vega.verifications;

import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.ta.abs.constants.DataListId;
import com.allianz.ta.abs.model.datalist.ABSDataListResponseModel;
import com.allianz.ta.abs.requests.AbsApiProvider;
import com.allianz.ta.vega.data.constants.ClaimStatusCodes;
import com.allianz.ta.vega.models.abs.ClaimInfo;
import com.allianz.ta.vega.models.claims.search.response.SearchClaimsResponseModel;
import com.allianz.ta.vega.requests.abs.TravelClaimsApiProvider;
import com.allianz.ta.vega.utils.converters.ClaimInfosSearchConverter;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.BFIVerification;
import com.google.gson.JsonSyntaxException;
import io.restassured.response.Response;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SearchClaimsVerification extends BFIVerification<SearchClaimsVerification> {
  private static final String SCHEME_PATH_200 =
      "schemes/claims/post/search/200_response_scheme.json";
  private SearchClaimsResponseModel[] responseModel;

  public SearchClaimsVerification(Response response) {
    super(response, SCHEME_PATH_200);
    try {
      responseModel = JsonUtils.deserialize(getResponseBody(), SearchClaimsResponseModel[].class);
      if (responseModel == null) {
        deserializeToErrorResponseModel();
      }
    } catch (JsonSyntaxException e) {
      deserializeToErrorResponseModel();
    }
  }

  public SearchClaimsVerification checkContractNumbers(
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
    ClaimInfosSearchConverter converter = new ClaimInfosSearchConverter();
    List<SearchClaimsResponseModel> expectedModels =
        converter.convertClaimInfosToClaimsResponse(claimInfos, contractNumber, dataList);
    assertThat(responseModel).containsExactlyInAnyOrderElementsOf(expectedModels);
    return this;
  }

  public SearchClaimsVerification checkAllClaimsMatchesContractNumber(String contractNumber) {
    List<String> contractNumbers =
        Arrays.stream(responseModel)
            .map(entry -> entry.contractNumber)
            .collect(Collectors.toList());
    assertThat(contractNumbers).isNotEmpty().allMatch(c -> c.equals(contractNumber));
    return this;
  }

  public SearchClaimsVerification checkAllClaimsMatchTheEventCode(String eventCode) {
    List<String> eventCodes =
        Arrays.stream(responseModel)
            .map(entry -> entry.event.eventCode)
            .collect(Collectors.toList());
    assertThat(eventCodes).isNotEmpty().allMatch(e -> e.equals(eventCode));
    return this;
  }

  public SearchClaimsVerification checkAllClaimsMatchTheClaimStatusCode(
      ClaimStatusCodes claimStatusCode) {
    boolean claimsMatchTheClaimStatusCode =
        Arrays.stream(responseModel)
            .allMatch(
                entry ->
                    entry.claimStatus.claimStatusCode.equals(claimStatusCode.name())
                        && entry.claimStatus.description.equals(claimStatusCode.getDescription()));
    assertThat(claimsMatchTheClaimStatusCode).isTrue();
    return this;
  }

  public SearchClaimsVerification checkIsEmpty() {
    checkIsEmpty(responseModel);
    return this;
  }

  public SearchClaimsVerification checkNotEmpty() {
    assertThat(responseModel).isNotEmpty();
    return this;
  }
}
