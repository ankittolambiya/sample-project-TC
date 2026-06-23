package com.allianz.ta.vega.document.downloadlink;

import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.ta.vega.data.GetDownloadLinkData.NON_EXISTENT_VALID_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.GetDownloadLinkData.RequestParameters.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.GetDownloadLinkData.RequestParameters.DOCUMENT_ID;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.GetDownloadLinkData;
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

public class GetDocumentDownloadLinkNegativeTest {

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

  @BeforeMethod
  public void createClaimAndUploadDocument() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);
    claimNumber = apiClaims.postClaims(requestBody).getClaimNumber();
    apiUploadDocument.uploadRandomTestDocumentWithWaiter(
        claimNumber, tccSteps.getTccResponseInformation().getDocumentTemplate());
    documentId = apiClaims.getClaimsByClaimNumber(claimNumber).getDocumentId();
  }

  @Test(
      description = "GET document download link with invalid azClaimNumber",
      dataProvider = "getInvalidAzClaimNumber",
      dataProviderClass = GetDownloadLinkData.class)
  public void getDownloadLinkWithInvalidClaimNumber(String azClaimNumber, String validationRule) {
    apiDocument
        .getDocumentDownloadLink(azClaimNumber, documentId)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004).invalidParameter(AZ_CLAIM_NUMBER).validationRule(validationRule));
  }

  @Test(description = "GET document download link with not existent azClaimNumber")
  public void getDownloadLinkWithNotExistentClaimNumber() {
    apiDocument
        .getDocumentDownloadLink(NON_EXISTENT_VALID_CLAIM_NUMBER, documentId)
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(AZ_CLAIM_NUMBER));
  }

  @Test(description = "GET document download link with invalid documentId")
  public void getDownloadLinkWithInvalidDocumentId() {
    apiDocument
        .getDocumentDownloadLink(claimNumber, documentId + 1)
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(DOCUMENT_ID));
  }

  @Test(description = "GET document download link when documents[] array is empty")
  public void getDownloadLinkWhenDocumentNotAddedToClaim() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);
    claimNumber = apiClaims.postClaims(requestBody).getClaimNumber();

    apiDocument
        .getDocumentDownloadLink(claimNumber, documentId)
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(DOCUMENT_ID));
  }

  @AfterMethod(alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
