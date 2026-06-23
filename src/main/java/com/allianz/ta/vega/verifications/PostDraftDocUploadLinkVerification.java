package com.allianz.ta.vega.verifications;

import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkResponseModel;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.BFIVerification;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

public class PostDraftDocUploadLinkVerification
    extends BFIVerification<PostDraftDocUploadLinkVerification> {

  private static final String SCHEME_PATH_200 =
      "schemes/draftdoc/uploadlink/200_response_scheme.json";

  private DraftDocUploadLinkResponseModel responseModel;

  public PostDraftDocUploadLinkVerification(Response response) {
    super(response, SCHEME_PATH_200);
    responseModel = JsonUtils.deserialize(getResponseBody(), DraftDocUploadLinkResponseModel.class);
    if (responseModel == null || responseModel.getUploadLink() == null) {
      deserializeToErrorResponseModel();
    }
  }

  public PostDraftDocUploadLinkVerification checkResponseParametersAreNotEmpty() {
    SoftAssertions sa = new SoftAssertions();
    sa.assertThat(responseModel.getUploadLink()).isNotBlank();
    sa.assertThat(responseModel.getDraftDocumentId()).isNotBlank();
    sa.assertAll();
    return this;
  }

  public DraftDocUploadLinkResponseModel getResponseModel() {
    return responseModel;
  }
}
