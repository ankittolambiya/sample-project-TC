package com.allianz.ta.vega.notes.get;

import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.ta.vega.data.GetClaimNotesData.NON_EXISTENT_VALID_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.GetNotesParameters.CLAIM_NUMBER;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.GetClaimNotesData;
import com.allianz.ta.vega.requests.NotesRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import org.testng.annotations.Test;

public class GetClaimNotesNegativeTest {

  private final NotesRequest api = new TravelClaimsApiProvider().getNotesRequest();

  @Test(
      description = "GET claim notes with invalid length of azClaimNumber path parameter",
      dataProvider = "getInvalidAzClaimNumber",
      dataProviderClass = GetClaimNotesData.class)
  public void getClaimsWithExceededClaimNumber(String azClaimNumber, String validationRule) {
    api.getClaimNotesByClaimNumber(azClaimNumber)
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(CLAIM_NUMBER).validationRule(validationRule));
  }

  @Test(description = "GET claim notes with non-existent claim number")
  public void getClaimNotesWithNonExistentClaimNumber() {
    api.getClaimNotesByClaimNumber(NON_EXISTENT_VALID_CLAIM_NUMBER)
        .is404WithErrorScheme()
        .containsError(error(CE019).invalidParameter(CLAIM_NUMBER));
  }
}
