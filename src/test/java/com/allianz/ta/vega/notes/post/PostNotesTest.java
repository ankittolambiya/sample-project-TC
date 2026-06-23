package com.allianz.ta.vega.notes.post;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.getExpectedDocumentName;
import static com.allianz.ta.vega.data.PostNotesData.generateNote;
import static com.allianz.ta.vega.data.PostUploadLinkData.generateDocumentUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.ta.vega.data.constants.ContractCategory.OP;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.COUNTRY_OF_RESIDENCE;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.PostNotesData;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkRequestModel;
import com.allianz.ta.vega.requests.ClaimTransitionRequest;
import com.allianz.ta.vega.requests.DocumentsApiProvider;
import com.allianz.ta.vega.requests.NotesRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.JsonUtils;
import java.util.List;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PostNotesTest {

  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final NotesRequest apiNotes = new TravelClaimsApiProvider().getNotesRequest();
  private final ClaimTransitionRequest apiClaimTransition =
      new TravelClaimsApiProvider().getClaimTransitionRequest();
  private TCCSteps tccSteps;
  private String azClaimNumber;

  @BeforeMethod(onlyForGroups = "ICS")
  public void prepareDataInDB() {
    tccSteps = new TCCSteps();
    String claimRequest = PostClaimsData.getRequestBodyAllFields(ICS);
    claimRequest = JsonUtils.changeFieldValueJsonPath(claimRequest, COUNTRY_OF_RESIDENCE, "AT");
    tccSteps.prepareDataInDB(claimRequest);
    azClaimNumber = apiClaims.postClaims(claimRequest).checkClaimIsCreated().getClaimNumber();
  }

  @Test(
      description = "Create notes with different category",
      dataProvider = "getAllNoteCategories",
      dataProviderClass = PostNotesData.class,
      groups = {"SMOKE", "ICS"})
  public void createNoteDifferentCategoryTest(String category) {
    String noteRequest = JsonUtils.serialize(List.of(generateNote().withCategory(category)));
    apiNotes.postNotes(azClaimNumber, noteRequest).is202WithNoBody();
  }

  @Test(description = "Create note for claim created by Open Policy contract")
  public void createNoteForOpenPolicyContract() {
    String claimRequest = PostClaimsData.getRequestBodyAllFields(OP);
    tccSteps.prepareDataInDB(claimRequest);

    String claimNumber = apiClaims.postClaims(claimRequest).checkClaimIsCreated().getClaimNumber();
    String noteRequest = JsonUtils.serialize(List.of(generateNote()));
    apiNotes.postNotes(claimNumber, noteRequest).is202WithNoBody();
  }

  @Test(description = "Create note for already transited claim")
  public void createNoteForTransitedClaim() {
    String claimRequest = PostClaimsData.getRequestBodyAllFields(ICS);
    claimRequest = JsonUtils.changeFieldValueJsonPath(claimRequest, COUNTRY_OF_RESIDENCE, "AT");
    tccSteps.prepareDataInDB(claimRequest);
    String claimNumber = apiClaims.postClaims(claimRequest).checkClaimIsCreated().getClaimNumber();

    DocumentSample document = getRandomDoc();
    DocumentUploadLinkRequestModel requestModel =
        generateDocumentUploadLinkRequest(
            tccSteps.getTccResponseInformation().getDocumentTemplate(), document);
    String uploadLink =
        new TravelClaimsApiProvider()
            .getDocumentRequest()
            .postDocumentUploadLink(claimNumber, requestModel)
            .is200WithSuccessScheme()
            .getLink();
    String expectedDocumentName = getExpectedDocumentName(requestModel);
    new DocumentsApiProvider()
        .getUploadDocumentRequest()
        .uploadDocumentByLink(uploadLink, document)
        .checkResponseCodeIs(200)
        .checkUploadedDocumentNameWithWaiter(claimNumber, expectedDocumentName);

    apiClaimTransition.claimTransitionBuilder(claimNumber).performRequest().is204NoBody();

    String noteRequest = JsonUtils.serialize(List.of(generateNote()));
    apiNotes.postNotes(claimNumber, noteRequest).is202WithNoBody();
  }

  @Test(description = "Create more then one notes in one request", groups = "ICS")
  public void createMoreThenOneNoteInOneRequest() {
    String noteRequest = JsonUtils.serialize(List.of(generateNote(), generateNote()));
    apiNotes.postNotes(azClaimNumber, noteRequest).is202WithNoBody();
  }

  @AfterMethod(alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
