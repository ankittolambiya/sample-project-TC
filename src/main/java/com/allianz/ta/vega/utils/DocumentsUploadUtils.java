package com.allianz.ta.vega.utils;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.getExpectedDocumentName;
import static com.allianz.ta.vega.data.PostUploadLinkData.generateDocumentUploadLinkRequest;
import static org.apache.http.HttpStatus.SC_OK;

import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkRequestModel;
import com.allianz.ta.vega.requests.DocumentsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.verifications.DocumentRequirementsVerification;

public class DocumentsUploadUtils {
  public static void uploadDocumentByTemplateId(String claimNumber, String templateId) {
    DocumentSample document = getRandomDoc();
    DocumentUploadLinkRequestModel requestModel =
        generateDocumentUploadLinkRequest(templateId, document);
    String uploadLink =
        new TravelClaimsApiProvider()
            .getDocumentRequest()
            .postDocumentUploadLink(claimNumber, requestModel)
            .is200WithSuccessScheme()
            .getLink();
    String expectedDocumentName = getExpectedDocumentName(requestModel);

    new DocumentsApiProvider()
        .getUploadDocumentRequest()
        .uploadDocumentByLink(uploadLink, document)
        .checkResponseCodeIs(SC_OK)
        .checkUploadedDocumentNameWithWaiter(claimNumber, expectedDocumentName);
  }

  public static void uploadDocument(
      String claimNumber, String templateId, DocumentRequirementsVerification requirements) {
    DocumentSample document = getRandomDoc();
    DocumentUploadLinkRequestModel requestModel =
        generateDocumentUploadLinkRequest(templateId, document);
    String uploadLink =
        new TravelClaimsApiProvider()
            .getDocumentRequest()
            .postDocumentUploadLink(claimNumber, requestModel)
            .is200WithSuccessScheme()
            .getLink();
    String expectedDocumentName = getExpectedDocumentName(requestModel);

    new DocumentsApiProvider()
        .getUploadDocumentRequest()
        .uploadDocumentByLink(uploadLink, document)
        .checkResponseCodeIs(SC_OK)
        .checkUploadedDocumentNameWithWaiter(
            claimNumber,
            requirements.getDocumentTypeBasedOnTemplateId(templateId),
            expectedDocumentName);
  }

  public static void uploadAnyDocument(
      String claimNumber, DocumentRequirementsVerification requirements) {
    uploadDocument(claimNumber, requirements.getAnyDocumentTemplate(), requirements);
  }

  public static void uploadAllRequiredDocuments(
      String claimNumber, DocumentRequirementsVerification requirements) {
    for (String templateId : requirements.getRequiredDocumentsTemplates()) {
      uploadDocument(claimNumber, templateId, requirements);
    }
  }
}
