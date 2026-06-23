package com.allianz.ta.vega.requests;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.getExpectedDocumentName;
import static com.allianz.ta.vega.data.PostUploadLinkData.generateDocumentUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.DocumentSample.RTF;
import static com.allianz.utils.FilesUtils.defineContentType;
import static io.restassured.RestAssured.given;

import com.allianz.requests.BaseRequest;
import com.allianz.requests.auth.NoAuthManager;
import com.allianz.ta.vega.data.DocumentProvider;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkRequestModel;
import com.allianz.ta.vega.verifications.UploadDocumentVerification;
import com.allianz.ta.vega.verifications.UploadDraftDocVerification;
import io.restassured.config.EncoderConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.response.Response;
import java.io.File;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class UploadDocumentRequest extends BaseRequest {

  UploadDocumentRequest(String baseUrl) {
    super(baseUrl, new NoAuthManager());
  }

  public UploadDocumentVerification uploadDocumentByLink(
      String uploadLink, DocumentSample document) {
    File file = DocumentProvider.getDocument(document);
    log.info("Making PUT call for upload document: {} to generated link: {}", file, uploadLink);
    requestSpecification
        .config(
            RestAssuredConfig.newConfig()
                .encoderConfig(
                    EncoderConfig.encoderConfig()
                        .appendDefaultContentCharsetToContentTypeIfUndefined(false)))
        .contentType(
            !document.equals(RTF)
                ? defineContentType(document.getPathToFile())
                : "application/rtf");
    Response response =
        given().spec(requestSpecification).body(file).urlEncodingEnabled(false).put(uploadLink);
    return new UploadDocumentVerification(response);
  }

  public void uploadRandomTestDocumentWithWaiter(String claimNumber, String documentTemplateId) {
    DocumentSample document = getRandomDoc();

    DocumentUploadLinkRequestModel requestModel =
        generateDocumentUploadLinkRequest(documentTemplateId, document);

    String uploadLink =
        new TravelClaimsApiProvider()
            .getDocumentRequest()
            .postDocumentUploadLink(claimNumber, requestModel)
            .getLink();
    String expectedDocumentName = getExpectedDocumentName(requestModel);

    new DocumentsApiProvider()
        .getUploadDocumentRequest()
        .uploadDocumentByLink(uploadLink, document)
        .checkUploadedDocumentNameWithWaiter(claimNumber, expectedDocumentName);
  }

  public UploadDraftDocVerification uploadDraftDocByLink(
      String uploadLink, DocumentSample document) {
    File file = DocumentProvider.getDocument(document);
    log.info(
        "Making PUT call for upload draft-document: {} to generated link: {}", file, uploadLink);
    requestSpecification
        .config(
            RestAssuredConfig.newConfig()
                .encoderConfig(
                    EncoderConfig.encoderConfig()
                        .appendDefaultContentCharsetToContentTypeIfUndefined(false)))
        .contentType(
            !document.equals(RTF)
                ? defineContentType(document.getPathToFile())
                : "application/rtf");
    Response response =
        given().spec(requestSpecification).body(file).urlEncodingEnabled(false).put(uploadLink);
    return new UploadDraftDocVerification(response);
  }
}
