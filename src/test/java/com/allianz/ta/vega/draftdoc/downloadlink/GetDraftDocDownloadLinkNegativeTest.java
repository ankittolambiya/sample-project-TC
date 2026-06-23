package com.allianz.ta.vega.draftdoc.downloadlink;

import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelDraftDocumentRequest;
import org.testng.annotations.Test;

public class GetDraftDocDownloadLinkNegativeTest {

  private final TravelDraftDocumentRequest apiDraftDoc =
      new TravelClaimsApiProvider().getDraftDocRequest();

  @Test(description = "GET draft-document download link when draftDocumentId not match UUID format")
  public void DraftDocumentIdHasNoUUIDFormat() {
    apiDraftDoc
        .getDraftDocDownloadLink("QQQ")
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("draftDocumentId"));
  }

  @Test(description = "GET draft-document download link when draftDocumentId not exist")
  public void DraftDocumentIdNotExist() {
    apiDraftDoc
        .getDraftDocDownloadLink("7b7e67ad-0b61-4033-a76e-2822ba0fd9aa")
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("draftDocumentId"));
  }
}
