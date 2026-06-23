package com.allianz.ta.vega.draftdoc.downloadlink;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.generateDraftDocUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;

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

public class GetDraftDocDownloadLinkTest {

  private final TravelDraftDocumentRequest apiDraftDoc =
      new TravelClaimsApiProvider().getDraftDocRequest();
  private final UploadDocumentRequest apiUploadDocument =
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
    apiUploadDocument
        .uploadDraftDocByLink(response.getUploadLink(), document)
        .checkResponseCodeIs(200)
        .checkUploadedDraftDocWithWaiter(response.getDraftDocumentId());
    draftDocumentId = response.getDraftDocumentId();
  }

  @Test(description = "GET document download link", groups = "SMOKE")
  public void getDocumentDownloadLink() {
    apiDraftDoc
        .getDraftDocDownloadLink(draftDocumentId)
        .is200WithSuccessScheme()
        .checkDownloadLinkExist();
  }

  @AfterMethod(groups = "SMOKE", alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
