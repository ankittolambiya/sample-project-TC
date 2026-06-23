package com.allianz.ta.vega.document.downloadlink;

import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.requests.DocumentsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.requests.TravelClaimsDocumentRequest;
import com.allianz.ta.vega.requests.UploadDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class GetDocumentDownloadLinkTest {

  private final TravelClaimsDocumentRequest apiDocument =
      new TravelClaimsApiProvider().getDocumentRequest();
  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final UploadDocumentRequest apiUploadDocument =
      new DocumentsApiProvider().getUploadDocumentRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private final ContractCategory contractCategory = ICS;
  private String claimNumber;
  private String documentId;

  @BeforeMethod(groups = "SMOKE")
  public void createClaimAndUploadDocument() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);
    claimNumber = apiClaims.postClaims(requestBody).getClaimNumber();
    apiUploadDocument.uploadRandomTestDocumentWithWaiter(
        claimNumber, tccSteps.getTccResponseInformation().getDocumentTemplate());
    documentId = apiClaims.getClaimsByClaimNumber(claimNumber).getDocumentId();
  }

  @Test(description = "GET document download link", groups = "SMOKE")
  public void getDocumentDownloadLink() {
    apiDocument
        .getDocumentDownloadLink(claimNumber, documentId)
        .is200WithSuccessScheme()
        .checkDownloadLinkExist();
  }

  @AfterMethod(groups = "SMOKE", alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
