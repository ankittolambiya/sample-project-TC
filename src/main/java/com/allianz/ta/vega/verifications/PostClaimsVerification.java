package com.allianz.ta.vega.verifications;

import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.ta.vega.models.claims.post.response.ClaimStatus;
import com.allianz.ta.vega.models.claims.post.response.PostClaimsResponseModel;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.BFIVerification;
import io.restassured.response.Response;

public class PostClaimsVerification extends BFIVerification<PostClaimsVerification> {

  private static final String SCHEME_PATH_201 =
      "schemes/claims/post/claims/201_response_scheme.json";

  private final PostClaimsResponseModel responseModel;

  public PostClaimsVerification(Response response) {
    super(response, SCHEME_PATH_201);
    responseModel = JsonUtils.deserialize(getResponseBody(), PostClaimsResponseModel.class);
    if (responseModel == null || responseModel.azClaimNumber == null) {
      deserializeToErrorResponseModel();
    }
  }

  public PostClaimsVerification checkClaimIsCreated() {
    is201WithSuccessScheme();
    assertThat(responseModel.azClaimNumber).isNotBlank();
    return this;
  }

  public PostClaimsVerification checkClaimStatusIs(ClaimStatus claimStatus) {
    assertThat(responseModel.claimStatus).isEqualTo(claimStatus);
    return this;
  }

  public String getClaimNumber() {
    return responseModel.azClaimNumber;
  }

  public PostClaimsVerification checkHeaderLocationExist() {
    assertThat(getResponse().getHeader("location"))
        .isEqualTo(String.format("/claims/%s", responseModel.azClaimNumber));
    return this;
  }

  public PostClaimsVerification checkHeaderLocationEmpty() {
    assertThat(getResponse().getHeader("location")).isNull();
    return this;
  }
}
