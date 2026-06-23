package com.allianz.ta.vega.verifications;

import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkResponseModel;
import com.allianz.utils.JsonUtils;
import io.restassured.response.Response;

public class PostDocumentUploadLinkVerification
    extends ClaimsBasicVerification<PostDocumentUploadLinkVerification> {

  private static final String SCHEME_PATH_200 =
      "schemes/document/uploadlink/200_response_scheme.json";

  private DocumentUploadLinkResponseModel responseModel;

  public PostDocumentUploadLinkVerification(Response response) {
    super(response, SCHEME_PATH_200);
    responseModel = JsonUtils.deserialize(getResponseBody(), DocumentUploadLinkResponseModel.class);
    if (responseModel == null || responseModel.getUploadLink() == null) {
      deserializeToErrorResponseModel();
    }
  }

  public PostDocumentUploadLinkVerification checkUploadLinkExists() {
    assertThat(responseModel.getUploadLink()).isNotBlank();
    return this;
  }

  public String getLink() {
    return responseModel.getUploadLink();
  }
}
