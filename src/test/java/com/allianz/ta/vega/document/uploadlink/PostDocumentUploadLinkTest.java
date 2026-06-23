package com.allianz.ta.vega.document.uploadlink;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostUploadLinkData.generateDocumentUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkRequestModel;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.requests.TravelClaimsDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class PostDocumentUploadLinkTest {

  private final TravelClaimsDocumentRequest apiDocument =
      new TravelClaimsApiProvider().getDocumentRequest();
  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private final ContractCategory contractCategory = ICS;

  @Test(description = "POST document upload link")
  public void getDocumentUploadLink() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);
    String claimNumber = apiClaims.postClaims(requestBody).getClaimNumber();

    DocumentUploadLinkRequestModel requestModel =
        generateDocumentUploadLinkRequest(
            tccSteps.getTccResponseInformation().getDocumentTemplate(), getRandomDoc());

    apiDocument
        .postDocumentUploadLink(claimNumber, requestModel)
        .is200WithSuccessScheme()
        .checkUploadLinkExists();
  }

  @AfterMethod(groups = "SMOKE", alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
