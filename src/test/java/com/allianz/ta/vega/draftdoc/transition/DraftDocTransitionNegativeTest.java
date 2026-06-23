package com.allianz.ta.vega.draftdoc.transition;

import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE033;
import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.DraftDocTransitionData.getRequestModel;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.generateDraftDocUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_ARRAY_ITEMS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_UNSUPPORTED_DRAFT_DOCUMENT;
import static com.allianz.ta.vega.data.constants.DraftDocTransitionParameters.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.DraftDocTransitionParameters.DRAFT_DOCUMENT_ID;
import static com.allianz.ta.vega.data.constants.DraftDocTransitionParameters.DRAFT_DOCUMENT_IDS;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.DraftDocTransitionData;
import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.data.constants.DraftDocTransitionParameters;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkRequestModel;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.requests.TravelDraftDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.JsonUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class DraftDocTransitionNegativeTest {

  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final TravelDraftDocumentRequest api = new TravelClaimsApiProvider().getDraftDocRequest();

  private final TCCSteps tccSteps = new TCCSteps();

  @Test(description = "Check error response when request body is empty")
  public void emptyRequestBodyTest() {
    api.postDraftDocTransition("").is400WithErrorScheme().consistOfError(error(CE002));
  }

  @Test(
      description = "Check error response when required parameter is missing",
      dataProvider = "getRequiredParameters",
      dataProviderClass = DraftDocTransitionData.class)
  public void missingAzClaimNumberTest(String path) {
    String requestBody = getRequestModel(generateRandomString(11), generateRandomString(30));
    requestBody = JsonUtils.removeFieldByJsonPath(requestBody, path);

    api.postDraftDocTransition(requestBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(path));
  }

  @Test(description = "Check error response when azClaimNumber has exceeded length")
  public void exceededLengthClaimNumberTest() {
    api.postDraftDocTransition(getRequestModel(generateRandomString(13), generateRandomString(30)))
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(DraftDocTransitionParameters.AZ_CLAIM_NUMBER)
                .validationRule(String.format(VR_MAX_LENGTH, 12)));
  }

  @Test(description = "Check error response when azClaimNumber has less then minimum length")
  public void lessThenMinimumLengthClaimNumberTest() {
    api.postDraftDocTransition(getRequestModel(generateRandomString(10), generateRandomString(30)))
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(DraftDocTransitionParameters.AZ_CLAIM_NUMBER)
                .validationRule(String.format(VR_MIN_LENGTH, 11)));
  }

  @Test(description = "Check error response when draftDocumentId has less then minimum length")
  public void lessThenMinimumLengthDraftDocIdTest() {
    api.postDraftDocTransition(getRequestModel(generateRandomString(11), ""))
        .is400WithErrorScheme()
        .consistOfErrors(
            error(CE004)
                .invalidParameter(String.format(DRAFT_DOCUMENT_ID, 0))
                .validationRule(String.format(VR_MIN_LENGTH, 1)),
            error(CE033).invalidParameter(String.format(DRAFT_DOCUMENT_ID, 0)));
  }

  @Test(description = "Check error response when draftDocumentId has blank value")
  public void draftDocIdHasBlankValueTest() {
    api.postDraftDocTransition(
            getRequestModel(generateRandomString(11), "   ", generateRandomString(30)))
        .is400WithErrorScheme()
        .consistOfError(error(CE033).invalidParameter(String.format(DRAFT_DOCUMENT_ID, 0)));
  }

  @Test(description = "Check error response when draftDocumentIds array is empty")
  public void emptyDraftDocArrayTest() {
    api.postDraftDocTransition(getRequestModel(generateRandomString(11)))
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(DRAFT_DOCUMENT_IDS)
                .validationRule(String.format(VR_MIN_ARRAY_ITEMS, 1)));
  }

  @Test(description = "Check error response when claim not found")
  public void claimNotFoundTest() {
    api.postDraftDocTransition(getRequestModel("00000000000", "1"))
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(AZ_CLAIM_NUMBER));
  }

  @Test(
      description = "Check error response when draft document is not uploaded",
      groups = "withPrepareDB")
  public void draftDocHasUnsupportedStatusTest() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(ContractCategory.ICS);
    tccSteps.prepareDataInDB(requestBody);
    DocumentSample document = getRandomDoc();

    DraftDocUploadLinkRequestModel requestModel =
        generateDraftDocUploadLinkRequest(
            tccSteps.getTccResponseInformation().getDocumentTemplate(), document);

    String draftDocumentId =
        api.postDraftDocUploadLink(requestModel)
            .is201WithSuccessScheme()
            .getResponseModel()
            .getDraftDocumentId();

    String azClaimNumber =
        apiClaims.postClaims(requestBody).is201WithSuccessScheme().getClaimNumber();

    api.postDraftDocTransition(getRequestModel(azClaimNumber, draftDocumentId))
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005)
                .invalidParameter(String.format(DRAFT_DOCUMENT_ID, 0))
                .validationRule(VR_UNSUPPORTED_DRAFT_DOCUMENT));
  }

  @AfterMethod(onlyForGroups = "withPrepareDB", alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
