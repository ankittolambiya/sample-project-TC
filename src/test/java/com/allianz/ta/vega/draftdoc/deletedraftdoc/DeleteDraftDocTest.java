package com.allianz.ta.vega.draftdoc.deletedraftdoc;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.generateDraftDocUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static org.apache.http.HttpStatus.SC_OK;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkRequestModel;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkResponseModel;
import com.allianz.ta.vega.requests.DocumentsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelDraftDocumentRequest;
import com.allianz.ta.vega.requests.UploadDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DeleteDraftDocTest {

  private final TravelDraftDocumentRequest apiDraftDoc =
      new TravelClaimsApiProvider().getDraftDocRequest();
  private final UploadDocumentRequest apiUploadDoc =
      new DocumentsApiProvider().getUploadDocumentRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private final ContractCategory contractCategory = ICS;
  private String draftDocumentId;

  @BeforeMethod(groups = "SMOKE")
  public void uploadDraftDocument() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);
    DocumentSample document = getRandomDoc();

    DraftDocUploadLinkRequestModel requestModel =
        generateDraftDocUploadLinkRequest(
            tccSteps.getTccResponseInformation().getDocumentTemplate(), document);

    DraftDocUploadLinkResponseModel response =
        apiDraftDoc
            .postDraftDocUploadLink(requestModel)
            .is201WithSuccessScheme()
            .getResponseModel();
    apiUploadDoc
        .uploadDraftDocByLink(response.getUploadLink(), document)
        .checkResponseCodeIs(SC_OK)
        .checkUploadedDraftDocWithWaiter(response.getDraftDocumentId());
    draftDocumentId = response.getDraftDocumentId();
  }

  @Test(description = "Delete draft-document successfully", groups = "SMOKE")
  public void deleteDraftDocument() {
    apiDraftDoc
        .deleteDraftDocument(draftDocumentId)
        .is204NoBody()
        .checkDocumentWasDeleted(draftDocumentId);
  }

  @AfterMethod(alwaysRun = true, groups = "SMOKE")
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
