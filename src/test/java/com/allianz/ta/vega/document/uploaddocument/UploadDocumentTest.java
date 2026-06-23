package com.allianz.ta.vega.document.uploaddocument;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.getExpectedDocumentName;
import static com.allianz.ta.vega.data.PostUploadLinkData.generateDocumentUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ContractCategory.OP;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkRequestModel;
import com.allianz.ta.vega.requests.DocumentsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.requests.TravelClaimsDocumentRequest;
import com.allianz.ta.vega.requests.UploadDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class UploadDocumentTest {
  private final TravelClaimsDocumentRequest apiDocument =
      new TravelClaimsApiProvider().getDocumentRequest();
  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final UploadDocumentRequest apiUploadDocument =
      new DocumentsApiProvider().getUploadDocumentRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private final ContractCategory contractCategory = OP;

  @Test(description = "PUT upload document test", groups = "SMOKE")
  public void putUploadDocumentTest() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);

    String claimNumber = apiClaims.postClaims(requestBody).getClaimNumber();
    DocumentSample document = getRandomDoc();

    DocumentUploadLinkRequestModel requestModel =
        generateDocumentUploadLinkRequest(
            tccSteps.getTccResponseInformation().getDocumentTemplate(), document);

    String uploadLink =
        apiDocument
            .postDocumentUploadLink(claimNumber, requestModel)
            .is200WithSuccessScheme()
            .getLink();
    String expectedDocumentName = getExpectedDocumentName(requestModel);

    apiUploadDocument
        .uploadDocumentByLink(uploadLink, document)
        .checkResponseCodeIs(200)
        .checkUploadedDocumentNameWithWaiter(claimNumber, expectedDocumentName);
  }

  @AfterMethod(groups = "SMOKE", alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
