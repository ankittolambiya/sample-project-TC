package com.allianz.ta.vega.verifications;

import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.ta.vega.models.document.downloadlink.DocumentDownloadLinkResponseModel;
import com.allianz.utils.JsonUtils;
import io.restassured.response.Response;

public class GetDocumentDownloadLinkVerification
    extends ClaimsBasicVerification<GetDocumentDownloadLinkVerification> {

  private static final String SCHEME_PATH_200 =
      "schemes/document/downloadlink/200_response_scheme.json";
  private DocumentDownloadLinkResponseModel responseModel;

  public GetDocumentDownloadLinkVerification(Response response) {
    super(response, SCHEME_PATH_200);
    responseModel =
        JsonUtils.deserialize(getResponseBody(), DocumentDownloadLinkResponseModel.class);
    if (responseModel == null || responseModel.getDownloadLink() == null) {
      deserializeToErrorResponseModel();
    }
  }

  public GetDocumentDownloadLinkVerification checkDownloadLinkExist() {
    assertThat(responseModel.getDownloadLink()).isNotBlank();
    return this;
  }

  public String getLink() {
    return responseModel.getDownloadLink();
  }
}
