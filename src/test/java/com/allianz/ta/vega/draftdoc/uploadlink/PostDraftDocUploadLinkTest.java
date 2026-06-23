package com.allianz.ta.vega.draftdoc.uploadlink;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.generateDraftDocUploadLinkRequest;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.generateDraftDocUploadLinkRequestWithAllFields;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.utils.StringUtils.generateRandomString;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkRequestModel;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelDraftDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class PostDraftDocUploadLinkTest {

  private final TravelDraftDocumentRequest apiDocument =
      new TravelClaimsApiProvider().getDraftDocRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private final ContractCategory contractCategory = ICS;

  @Test(description = "POST draft-document upload link with required fields", groups = "SMOKE")
  public void getDocumentUploadLink() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);

    DraftDocUploadLinkRequestModel requestModel =
        generateDraftDocUploadLinkRequest(
            tccSteps.getTccResponseInformation().getDocumentTemplate(), getRandomDoc());

    apiDocument
        .postDraftDocUploadLink(requestModel)
        .is201WithSuccessScheme()
        .checkResponseParametersAreNotEmpty();
  }

  @Test(description = "POST draft-document upload link with all fields")
  public void getDocumentUploadLinkAllFields() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);

    DraftDocUploadLinkRequestModel requestModel =
        generateDraftDocUploadLinkRequestWithAllFields(
            tccSteps.getTccResponseInformation().getDocumentTemplate(),
            getRandomDoc(),
            generateRandomString(150));

    apiDocument
        .postDraftDocUploadLink(requestModel)
        .is201WithSuccessScheme()
        .checkResponseParametersAreNotEmpty();
  }

  @AfterMethod(alwaysRun = true)
  public void clearDB() {
    tccSteps.clearDataInDB();
  }
}
