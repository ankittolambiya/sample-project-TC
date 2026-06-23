package com.allianz.ta.vega.draftdoc.downloaddraftdoc;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.generateDraftDocUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkRequestModel;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkResponseModel;
import com.allianz.ta.vega.requests.DocumentsApiProvider;
import com.allianz.ta.vega.requests.DownloadDocumentRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelDraftDocumentRequest;
import com.allianz.ta.vega.requests.UploadDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DownloadDraftDocTest {

  private final TravelDraftDocumentRequest apiDraftDoc =
      new TravelClaimsApiProvider().getDraftDocRequest();
  private final UploadDocumentRequest apiUploadDoc =
      new DocumentsApiProvider().getUploadDocumentRequest();
  private final DownloadDocumentRequest apiDownloadDoc =
      new DocumentsApiProvider().getDownloadDocumentRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private final ContractCategory contractCategory = ICS;
  private String draftDocumentId;
  private DocumentSample documentInTest;

  @BeforeMethod(groups = "SMOKE")
  public void uploadDraftDocument() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);
    documentInTest = getRandomDoc();

    DraftDocUploadLinkRequestModel requestModel =
        generateDraftDocUploadLinkRequest(
            tccSteps.getTccResponseInformation().getDocumentTemplate(), documentInTest);

    DraftDocUploadLinkResponseModel response =
        apiDraftDoc
            .postDraftDocUploadLink(requestModel)
            .is201WithSuccessScheme()
            .getResponseModel();
    apiUploadDoc
        .uploadDraftDocByLink(response.getUploadLink(), documentInTest)
        .checkResponseCodeIs(200)
        .checkUploadedDraftDocWithWaiter(response.getDraftDocumentId());
    draftDocumentId = response.getDraftDocumentId();
  }

  @Test(description = "Document draft document test", groups = "SMOKE")
  public void downloadDraftDocTest() {
    String downloadLink =
        apiDraftDoc
            .getDraftDocDownloadLink(draftDocumentId)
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
