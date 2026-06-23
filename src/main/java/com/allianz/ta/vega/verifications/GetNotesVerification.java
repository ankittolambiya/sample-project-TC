package com.allianz.ta.vega.verifications;

import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.ta.vega.models.notes.get.GetNotesResponse;
import com.allianz.utils.JsonUtils;
import com.allianz.verifications.BFIVerification;
import com.google.gson.JsonSyntaxException;
import io.restassured.response.Response;

public class GetNotesVerification extends BFIVerification<GetNotesVerification> {

  private static final String SCHEME_PATH_200 = "schemes/notes/200_response_scheme.json";

  private GetNotesResponse[] responseModel;

  public GetNotesVerification(Response response) {
    super(response, SCHEME_PATH_200);
    try {
      responseModel = JsonUtils.deserialize(getResponseBody(), GetNotesResponse[].class);
      if (responseModel == null) {
        deserializeToErrorResponseModel();
      }
    } catch (JsonSyntaxException e) {
      deserializeToErrorResponseModel();
    }
  }

  public GetNotesVerification checkResponseModel(GetNotesResponse expectedModel) {
    assertThat(responseModel).isEqualTo(expectedModel);
    return this;
  }

  public GetNotesVerification checkIsEmpty() {
    checkIsEmpty(responseModel);
    return this;
  }

  public GetNotesVerification checkNotEmpty() {
    assertThat(responseModel).isNotEmpty();
    return this;
  }
}
