package com.allianz.ta.vega.verifications;

import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.ta.vega.models.draftdoc.downloadlink.DraftDocDownloadLinkResponseModel;
import com.allianz.utils.JsonUtils;
import io.restassured.response.Response;

public class GetDraftDocDownloadLinkVerification
    extends ClaimsBasicVerification<GetDraftDocDownloadLinkVerification> {

  private static final String SCHEME_PATH_200 =
      "schemes/draftdoc/downloadlink/200_response_scheme.json";
  private DraftDocDownloadLinkResponseModel responseModel;

  public GetDraftDocDownloadLinkVerification(Response response) {
    super(response, SCHEME_PATH_200);
    responseModel =
        JsonUtils.deserialize(getResponseBody(), DraftDocDownloadLinkResponseModel.class);
    if (responseModel == null || responseModel.getDownloadLink() == null) {
      deserializeToErrorResponseModel();
    }
  }

  public GetDraftDocDownloadLinkVerification checkDownloadLinkExist() {
    assertThat(responseModel.getDownloadLink()).isNotBlank();
    return this;
  }

  public String getLink() {
    return responseModel.getDownloadLink();
  }
}
