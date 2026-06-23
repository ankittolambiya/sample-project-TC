package com.allianz.ta.vega.requests;

import static com.allianz.ta.vega.requests.TravelClaimsBaseRequest.Endpoints.DRAFT_DOCUMENT;
import static com.allianz.ta.vega.requests.TravelClaimsBaseRequest.Endpoints.DRAFT_DOC_TRANSITION;
import static com.allianz.ta.vega.requests.TravelClaimsBaseRequest.Endpoints.DRAFT_DOC_UPLOAD_LINK;

import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkRequestModel;
import com.allianz.ta.vega.verifications.DeleteDraftDocVerification;
import com.allianz.ta.vega.verifications.GetDraftDocDownloadLinkVerification;
import com.allianz.ta.vega.verifications.PostDraftDocTransitionVerification;
import com.allianz.ta.vega.verifications.PostDraftDocUploadLinkVerification;
import com.allianz.utils.JsonUtils;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class TravelDraftDocumentRequest extends TravelClaimsBaseRequest {

  TravelDraftDocumentRequest() {
    super();
  }

  public PostDraftDocUploadLinkVerification postDraftDocUploadLink(
      DraftDocUploadLinkRequestModel model) {

    return postDraftDocUploadLink(JsonUtils.serialize(model));
  }

  public PostDraftDocUploadLinkVerification postDraftDocUploadLink(String jsonBody) {
    log.info("Making POST call to draft-document upload link endpoint");

    Response response = post(DRAFT_DOC_UPLOAD_LINK, jsonBody);
    return new PostDraftDocUploadLinkVerification(response);
  }

  public GetDraftDocDownloadLinkVerification getDraftDocDownloadLink(String draftDocumentId) {
    log.info(
        "Making GET call to draft-document download link endpoint: draftDocumentId = {}",
        draftDocumentId);
    Response response =
        RestAssured.given()
            .spec(defaultPostSpecification())
            .accept(ContentType.JSON)
            .post(String.format(Endpoints.DRAFT_DOC_DOWNLOAD_LINK, draftDocumentId))
            .andReturn();
    return new GetDraftDocDownloadLinkVerification(response);
  }

  public DeleteDraftDocVerification deleteDraftDocument(String draftDocumentId) {
    log.info("Performing DELETE call for delete draft-document endpoint");
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .contentType(defaultContentType)
            .delete(String.format(DRAFT_DOCUMENT, draftDocumentId));
    return new DeleteDraftDocVerification(response);
  }

  public PostDraftDocTransitionVerification postDraftDocTransition(String jsonBody) {
    Response response = post(DRAFT_DOC_TRANSITION, jsonBody);
    return new PostDraftDocTransitionVerification(response);
  }
}
