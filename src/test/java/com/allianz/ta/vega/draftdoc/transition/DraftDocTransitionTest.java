package com.allianz.ta.vega.draftdoc.transition;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.DraftDocTransitionData.getRequestModel;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.generateDraftDocUploadLinkRequest;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkRequestModel;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkResponseModel;
import com.allianz.ta.vega.requests.DocumentsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.requests.TravelDraftDocumentRequest;
import com.allianz.ta.vega.requests.UploadDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class DraftDocTransitionTest {

  private final TravelDraftDocumentRequest api = new TravelClaimsApiProvider().getDraftDocRequest();
  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final UploadDocumentRequest apiUploadDocument =
      new DocumentsApiProvider().getUploadDocumentRequest();

  private final TCCSteps tccSteps = new TCCSteps();

  @Test(description = "Transition draft document")
  public void draftDocTransitionTest() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(ContractCategory.ICS);
    tccSteps.prepareDataInDB(requestBody);
    DocumentSample document = getRandomDoc();

    DraftDocUploadLinkRequestModel requestModel =
        generateDraftDocUploadLinkRequest(
            tccSteps.getTccResponseInformation().getDocumentTemplate(), document);

    DraftDocUploadLinkResponseModel response =
        api.postDraftDocUploadLink(requestModel).is201WithSuccessScheme().getResponseModel();

    apiUploadDocument
        .uploadDraftDocByLink(response.getUploadLink(), document)
        .checkResponseCodeIs(200)
        .checkUploadedDraftDocWithWaiter(response.getDraftDocumentId());

    String azClaimNumber =
        apiClaims.postClaims(requestBody).is201WithSuccessScheme().getClaimNumber();

    api.postDraftDocTransition(getRequestModel(azClaimNumber, response.getDraftDocumentId()))
        .is202WithNoBody();
  }

  @AfterMethod(alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
