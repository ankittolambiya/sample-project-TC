package com.allianz.ta.vega.draftdoc.deletedraftdoc;

import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.generateDraftDocUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.DeleteDraftDocumentData;
import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkRequestModel;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkResponseModel;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelDraftDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DeleteDraftDocNegativeTest {

  private final TravelDraftDocumentRequest apiDraftDoc =
      new TravelClaimsApiProvider().getDraftDocRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private final ContractCategory contractCategory = ICS;
  private String draftDocumentId;
  private DocumentSample documentInTest;

  @BeforeMethod(groups = "SMOKE")
  public void getUploadDraftDocumentId() {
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
    draftDocumentId = response.getDraftDocumentId();
  }

  @Test(
      description = "Delete draft-document when id has not uuid format",
      dataProvider = "getInvalidDraftDocumentIds",
      dataProviderClass = DeleteDraftDocumentData.class)
  public void invalidDraftDocumentId(String draftDocumentId) {
    apiDraftDoc
        .deleteDraftDocument(draftDocumentId)
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("draftDocumentId"));
  }

  @Test(description = "Delete draft-document witch not uploaded")
  public void notUploadedDraftDocument() {
    apiDraftDoc
        .deleteDraftDocument(draftDocumentId)
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("draftDocumentId"));
  }

  @Test(description = "Delete non-existent draft-document (already deleted)")
  public void nonexistentDraftDocument() {
    apiDraftDoc
        .deleteDraftDocument(draftDocumentId)
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("draftDocumentId"));
  }
}
