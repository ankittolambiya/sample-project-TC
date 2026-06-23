package com.allianz.ta.vega.document.downloaddocument;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.getExpectedDocumentName;
import static com.allianz.ta.vega.data.PostUploadLinkData.generateDocumentUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkRequestModel;
import com.allianz.ta.vega.requests.DocumentsApiProvider;
import com.allianz.ta.vega.requests.DownloadDocumentRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.requests.TravelClaimsDocumentRequest;
import com.allianz.ta.vega.requests.UploadDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DownloadDocumentTest {

  private final TravelClaimsDocumentRequest apiDocument =
      new TravelClaimsApiProvider().getDocumentRequest();
  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final UploadDocumentRequest apiUploadDoc =
      new DocumentsApiProvider().getUploadDocumentRequest();
  private final DownloadDocumentRequest apiDownloadDoc =
      new DocumentsApiProvider().getDownloadDocumentRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private final ContractCategory contractCategory = ICS;
  private DocumentSample documentInTest;
  private String claimNumber;
  private String documentId;

  @BeforeMethod(groups = "SMOKE")
  public void createClaimAndUploadDocument() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);
    claimNumber = apiClaims.postClaims(requestBody).getClaimNumber();
    documentInTest = getRandomDoc();
    DocumentUploadLinkRequestModel requestModel =
        generateDocumentUploadLinkRequest(
            tccSteps.getTccResponseInformation().getDocumentTemplate(), documentInTest);

    String uploadLink =
        apiDocument
            .postDocumentUploadLink(claimNumber, requestModel)
            .is200WithSuccessScheme()
            .getLink();
    String expectedDocumentName = getExpectedDocumentName(requestModel);

    apiUploadDoc
        .uploadDocumentByLink(uploadLink, documentInTest)
        .checkResponseCodeIs(200)
        .checkUploadedDocumentNameWithWaiter(claimNumber, expectedDocumentName);
    documentId = apiClaims.getClaimsByClaimNumber(claimNumber).getDocumentId();
  }

  @Test(description = "Document download test", groups = "SMOKE")
  public void downloadDocumentTest() {
    String downloadLink =
        apiDocument
            .getDocumentDownloadLink(claimNumber, documentId)
            .is200WithSuccessScheme()
            .checkDownloadLinkExist()
            .getLink();

    apiDownloadDoc
        .downloadDocumentByLink(downloadLink)
        .checkResponseCodeIs(200)
        .isBodyNotEmpty()
        .checkDocumentIsEqualTo(documentInTest);
  }

  @AfterMethod(groups = "SMOKE", alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
