package com.allianz.ta.vega.notes.get;

import static com.allianz.ta.vega.data.GetClaimNotesData.CLAIM_NUMBER_HAVING_NOTES;
import static com.allianz.ta.vega.data.constants.ContractCategory.OP;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.requests.NotesRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class GetClaimNotesTest {

  private final ThreadLocal<TCCSteps> tccSteps = new ThreadLocal<>();

  private final ContractCategory contractCategory = OP;

  private final TravelClaimsClaimsRequest travelClaimsApi =
      new TravelClaimsApiProvider().getClaimsRequest();

  private final NotesRequest api = new TravelClaimsApiProvider().getNotesRequest();

  @BeforeMethod(onlyForGroups = "CLAIM_WITHOUT_NOTES_SCENARIO")
  public void setup() {
    tccSteps.set(new TCCSteps());
  }

  @Test(description = "Notes found for given azClaimNumber")
  public void getClaimNumberHavingNotes() {
    api.getClaimNotesByClaimNumber(CLAIM_NUMBER_HAVING_NOTES)
        .is200WithSuccessScheme()
        .checkNotEmpty();
  }

  @Test(
      description = "Claim without notes for given azClaimNumber",
      groups = "CLAIM_WITHOUT_NOTES_SCENARIO")
  public void getClaimNumberWithoutNotes() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);

    String newlyGenerated_azClaimNumber =
        travelClaimsApi.postClaims(requestBody).checkClaimIsCreated().getClaimNumber();

    api.getClaimNotesByClaimNumber(newlyGenerated_azClaimNumber)
        .is200WithSuccessScheme()
        .checkIsEmpty();
  }

  @AfterMethod(onlyForGroups = "CLAIM_WITHOUT_NOTES_SCENARIO", alwaysRun = true)
  public void cleanDB() {
    tccSteps.get().clearDataInDB();
  }
}
