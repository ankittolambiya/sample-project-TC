package com.allianz.ta.vega.claims.transition;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_MIN_LENGTH;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_UNSUPPORTED_CLAIM_CONFIGURATION;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.GetClaimsData.CLAIM_CONFIG_NOT_FOUND;
import static com.allianz.ta.vega.data.PostUploadLinkData.generateDocumentUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_AT_LEAST_1_DOCUMENT_MUST_BE_UPLOADED;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_CANNOT_BE_THE_ONLY_DOCUMENT;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_REQUIRED_DOCUMENT_TYPE_MUST_BE_ATTACHED_TO_THE_CLAIM;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_WRONG_FORMAT_BOOLEAN;
import static com.allianz.ta.vega.data.constants.CountryOfResidence.getCountriesWithNoRequiredDocumentsNeeded;
import static com.allianz.ta.vega.data.constants.CountryOfResidence.getCountriesWithRequiredDocumentsNeeded;
import static com.allianz.ta.vega.data.constants.DefaultClaimStatuses.COMPLETE_WITHOUT_DOCUMENTS;
import static com.allianz.ta.vega.data.constants.PostClaimTransitionParameters.IS_REIMBURSEMENT_FEE_CHANGE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.COUNTRY_OF_RESIDENCE;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.DocumentProvider;
import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.data.constants.DocumentType;
import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkRequestModel;
import com.allianz.ta.vega.requests.ClaimTransitionRequest;
import com.allianz.ta.vega.requests.DocumentRequirementsRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.ta.vega.utils.DocumentsUploadUtils;
import com.allianz.ta.vega.verifications.DocumentRequirementsVerification;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.ListUtils;
import com.allianz.utils.StringUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class ClaimTransitionNegativeTest {

  private final TravelClaimsClaimsRequest api = new TravelClaimsApiProvider().getClaimsRequest();
  private final ClaimTransitionRequest apiClaimTransition =
      new TravelClaimsApiProvider().getClaimTransitionRequest();
  private final DocumentRequirementsRequest apiGetDocumentsRequirements =
      new TravelClaimsApiProvider().getDocumentRequirementsRequest();

  private final TCCSteps tccSteps = new TCCSteps();

  @Test(description = "Transit claim when azClaimNumber has exceeded length")
  public void exceededLengthClaimNumber() {
    apiClaimTransition
        .claimTransitionBuilder(StringUtils.generateRandomString(13))
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("azClaimNumber")
                .validationRule(String.format(VR_MAX_LENGTH, 12)));
  }

  @Test(description = "Transit claim when azClaimNumber has less then minimum length")
  public void lessThenMinimumLengthClaimNumber() {
    apiClaimTransition
        .claimTransitionBuilder(StringUtils.generateRandomString(10))
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("azClaimNumber")
                .validationRule(String.format(VALIDATION_RULE_MIN_LENGTH, 11)));
  }

  @Test(description = "Transit claim when claim not found")
  public void ClaimNotFound() {
    apiClaimTransition
        .claimTransitionBuilder("00000000000")
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter("azClaimNumber"));
  }

  @Test(description = "Transit claim when claim has being processed", groups = "withPrepareDB")
  public void ClaimBeingProcessed() {
    String requestBody = PostClaimsData.getRequestBodyOnlyRequiredFields(ContractCategory.ICS);
    requestBody = JsonUtils.changeFieldValueJsonPath(requestBody, COUNTRY_OF_RESIDENCE, "AT");
    tccSteps.prepareDataInDB(requestBody);

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    DocumentSample document = getRandomDoc();
    DocumentUploadLinkRequestModel requestModel =
        generateDocumentUploadLinkRequest(
            tccSteps.getTccResponseInformation().getDocumentTemplate(), document);

    DocumentsUploadUtils.uploadDocumentByTemplateId(
        claimNumber, tccSteps.getTccResponseInformation().getDocumentTemplate());

    apiClaimTransition
        .claimTransitionBuilder(claimNumber)
        .performRequest()
        .is204NoBody()
        .checkErrorWhenTransitingAlreadyProcessingClaim(claimNumber);
  }

  @Test(
      description = "Transit claim when associations not found",
      groups = {"SMOKE", "withPrepareDB"})
  public void AssociationsNotFound() {
    String requestBody = PostClaimsData.getRequestBodyOnlyRequiredFields(ContractCategory.ICS);
    requestBody = JsonUtils.changeFieldValueJsonPath(requestBody, COUNTRY_OF_RESIDENCE, "AT");
    tccSteps.prepareDataInDB(requestBody);

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    tccSteps.clearDataInDB();

    apiClaimTransition
        .claimTransitionBuilder(claimNumber)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005).validationRule(VALIDATION_RULE_UNSUPPORTED_CLAIM_CONFIGURATION));
  }

  @Test(
      description =
          "Transit claim when no documents uploaded (countries for which at least 1 document must be uploaded)",
      groups = "SMOKE")
  public void noDocumentsUploadedForNonRequiredCountries() {
    String requestBody =
        PostClaimsData.getRequestBodyByCountry(
            ListUtils.getRandomObject(getCountriesWithNoRequiredDocumentsNeeded()));

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    apiClaimTransition
        .claimTransitionBuilder(claimNumber)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE005).validationRule(VR_AT_LEAST_1_DOCUMENT_MUST_BE_UPLOADED));
  }

  @Test(
      description = "Transit claim when no required documents uploaded for SNCF member",
      dataProvider = "isReimbursementFeeChangeFlag",
      dataProviderClass = PostClaimsData.class,
      groups = "SMOKE")
  public void noDocumentsUploadedForSNCFMember(boolean isReimbursementFeeChange) {
    String requestBody = PostClaimsData.getRequestBodySNCFMember();

    DocumentRequirementsVerification documentRequirements =
        apiGetDocumentsRequirements
            .documentRequirementsBuilder()
            .setFieldsFromBody(requestBody)
            .isReimbursementFeeChange(isReimbursementFeeChange)
            .performRequest();

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    String requiredDocuments = String.join(", ", documentRequirements.getRequiredDocumentsTypes());

    apiClaimTransition
        .claimTransitionBuilder(claimNumber)
        .isReimbursementFeeChange(isReimbursementFeeChange)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005)
                .validationRule(
                    String.format(
                        VR_REQUIRED_DOCUMENT_TYPE_MUST_BE_ATTACHED_TO_THE_CLAIM,
                        requiredDocuments)));
  }

  @Test(
      description = "Transit claim with invalid isReimbursementFeeChange value for SNCF member",
      groups = "SMOKE")
  public void invalidIsReimbursementFeeChangeParameterTest() {
    String requestBody = PostClaimsData.getRequestBodySNCFMember();

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    ClaimTransitionRequest.ClaimTransitionBuilder claimTransitionBuilder =
        apiClaimTransition.claimTransitionBuilder(claimNumber);

    claimTransitionBuilder
        .getQueryParameters()
        .put(IS_REIMBURSEMENT_FEE_CHANGE, StringUtils.generateRandomString(5));

    claimTransitionBuilder
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(IS_REIMBURSEMENT_FEE_CHANGE)
                .validationRule(VR_WRONG_FORMAT_BOOLEAN));
  }

  @Test(description = "Check error response when Claim summary document only uploaded to the claim")
  public void transitClaimWithClaimSummaryOnly() {
    String requestBody =
        PostClaimsData.getRequestBodyByCountry(
            ListUtils.getRandomObject(getCountriesWithNoRequiredDocumentsNeeded()));

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    DocumentsUploadUtils.uploadDocumentByTemplateId(
        claimNumber, DocumentProvider.CLAIM_SUMMARY_TEMPLATE_ID);

    apiClaimTransition
        .claimTransitionBuilder(claimNumber)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005)
                .validationRule(String.format(VR_CANNOT_BE_THE_ONLY_DOCUMENT, DocumentType.CLSUM)));
  }

  @Test(
      description =
          "Transit claim when no documents uploaded (countries for which all the required documents must be uploaded)",
      groups = "SMOKE")
  public void noDocumentsUploadedForRequiredCountries() {
    String requestBody =
        PostClaimsData.getRequestBodyByCountry(
            ListUtils.getRandomObject(getCountriesWithRequiredDocumentsNeeded()));
    DocumentRequirementsVerification documentRequirements =
        apiGetDocumentsRequirements
            .documentRequirementsBuilder()
            .setFieldsFromBody(requestBody)
            .performRequest();

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    apiClaimTransition
        .claimTransitionBuilder(claimNumber)
        .performRequest()
        .is400WithErrorScheme()
        .checkRequiredDocumentTypesMustBeAttachedRule(
            documentRequirements.getRequiredDocumentsTypes());
  }

  @Test(
      description =
          "Transit claim when only a non-required document uploaded (countries for which all the required documents must be uploaded)",
      groups = "SMOKE")
  public void onlyNonRequiredDocumentUploadedForRequiredCountries() {
    String requestBody =
        PostClaimsData.getRequestBodyByCountry(
            ListUtils.getRandomObject(getCountriesWithRequiredDocumentsNeeded()));
    DocumentRequirementsVerification documentRequirements =
        apiGetDocumentsRequirements
            .documentRequirementsBuilder()
            .setFieldsFromBody(requestBody)
            .performRequest();
    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    String nonRequiredTemplate =
        ListUtils.getRandomObject(documentRequirements.getNonRequiredDocumentsTemplates());

    DocumentsUploadUtils.uploadDocument(claimNumber, nonRequiredTemplate, documentRequirements);

    apiClaimTransition
        .claimTransitionBuilder(claimNumber)
        .performRequest()
        .is400WithErrorScheme()
        .checkRequiredDocumentTypesMustBeAttachedRule(
            documentRequirements.getRequiredDocumentsTypes());
  }

  @Test(description = "Transit claim when claim configuration not found")
  public void claimConfigurationNotFoundTest() {
    apiClaimTransition
        .claimTransitionBuilder(CLAIM_CONFIG_NOT_FOUND)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005).validationRule(VALIDATION_RULE_UNSUPPORTED_CLAIM_CONFIGURATION));
  }

  @AfterMethod(alwaysRun = true, onlyForGroups = "withPrepareDB")
  public void clearDB() {
    tccSteps.clearDataInDB();
  }
}
