package com.allianz.ta.vega.draftdoc.uploaddraftdocument;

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
import org.testng.annotations.Test;

public class UploadDraftDocTest {
  private final TravelDraftDocumentRequest apiDraftDoc =
      new TravelClaimsApiProvider().getDraftDocRequest();
  private final UploadDocumentRequest apiUploadDocument =
      new DocumentsApiProvider().getUploadDocumentRequest();

  private final TCCSteps tccSteps = new TCCSteps();
  private final ContractCategory contractCategory = ICS;

  @Test(description = "PUT upload draft-document test", groups = "SMOKE")
  public void putUploadDraftDocumentTest() {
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
    tccSteps.clearDataInDB();
  }

  @AfterMethod(alwaysRun = true)
  public void clearDB() {
    tccSteps.clearDataInDB();
  }
}
