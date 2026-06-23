package com.allianz.ta.vega.requests;

import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkRequestModel;
import com.allianz.ta.vega.verifications.GetDocumentDownloadLinkVerification;
import com.allianz.ta.vega.verifications.PostDocumentUploadLinkVerification;
import com.allianz.utils.JsonUtils;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class TravelClaimsDocumentRequest extends TravelClaimsBaseRequest {

  public TravelClaimsDocumentRequest() {
    super();
  }

  public PostDocumentUploadLinkVerification postDocumentUploadLink(
      String azClaimNumber, DocumentUploadLinkRequestModel model) {

    return postDocumentUploadLink(azClaimNumber, JsonUtils.serialize(model));
  }

  public PostDocumentUploadLinkVerification postDocumentUploadLink(
      String azClaimNumber, String jsonBody) {
    log.info(
        "Making POST call to document upload link endpoint: azClaimNumber - {}", azClaimNumber);

    Response response =
        post(String.format(Endpoints.DOCUMENT_UPLOAD_LINK, azClaimNumber), jsonBody);
    return new PostDocumentUploadLinkVerification(response);
  }

  public GetDocumentDownloadLinkVerification getDocumentDownloadLink(
      String azClaimNumber, String documentId) {
    log.info(
        "Making GET call to document download link endpoint: azClaimNumber -{}, documentId = {}",
        azClaimNumber,
        documentId);

    Response response =
        get(String.format(Endpoints.DOCUMENT_DOWNLOAD_LINK, azClaimNumber, documentId));
    return new GetDocumentDownloadLinkVerification(response);
  }
}
