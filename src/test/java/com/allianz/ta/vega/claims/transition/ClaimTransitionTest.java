package com.allianz.ta.vega.claims.transition;

import static com.allianz.ta.vega.data.constants.CountryOfResidence.getCountriesWithNoRequiredDocumentsNeeded;
import static com.allianz.ta.vega.data.constants.CountryOfResidence.getCountriesWithRequiredDocumentsNeeded;
import static com.allianz.ta.vega.data.constants.DefaultClaimStatuses.COMPLETE_WITHOUT_DOCUMENTS;
import static com.allianz.ta.vega.data.constants.DefaultClaimStatuses.SUBMITTED;

import com.allianz.ta.vega.data.DocumentProvider;
import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.models.claims.get.claimNumber.response.ClaimStatusWithDate;
import com.allianz.ta.vega.requests.ClaimTransitionRequest;
import com.allianz.ta.vega.requests.DocumentRequirementsRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.utils.DocumentsUploadUtils;
import com.allianz.ta.vega.verifications.DocumentRequirementsVerification;
import com.allianz.utils.ListUtils;
import java.time.LocalDate;
import org.testng.annotations.Test;

public class ClaimTransitionTest {

  private final TravelClaimsClaimsRequest api = new TravelClaimsApiProvider().getClaimsRequest();
  private final ClaimTransitionRequest apiClaimTransition =
      new TravelClaimsApiProvider().getClaimTransitionRequest();
  private final DocumentRequirementsRequest apiGetDocumentsRequirements =
      new TravelClaimsApiProvider().getDocumentRequirementsRequest();

  @Test(
      description =
          "Transit claim for the following countries: AT, BG, CH, CZ, DE, ES, GB, HU, IT, NL, RO, HR (at least 1 document should be uploaded)")
  public void transitClaimWithAnyDocument() {
    String requestBody =
        PostClaimsData.getRequestBodyByCountry(
            ListUtils.getRandomObject(getCountriesWithNoRequiredDocumentsNeeded()));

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

    DocumentsUploadUtils.uploadAnyDocument(claimNumber, documentRequirements);

    apiClaimTransition.claimTransitionBuilder(claimNumber).performRequest().is204NoBody();

    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimStatusWithWaiter(
            new ClaimStatusWithDate(SUBMITTED).withUpdateDate(LocalDate.now().toString()));
  }

  @Test(
      description =
          "Transit claim for the following countries: AT, BG, CH, CZ, DE, ES, GB, HU, IT, NL, RO, HR (at least 1 document should be uploaded and Claim summary)")
  public void transitClaimWithAnyDocumentAndClaimSummary() {
    String requestBody =
        PostClaimsData.getRequestBodyByCountry(
            ListUtils.getRandomObject(getCountriesWithNoRequiredDocumentsNeeded()));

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

    DocumentsUploadUtils.uploadAnyDocument(claimNumber, documentRequirements);

    DocumentsUploadUtils.uploadDocumentByTemplateId(
        claimNumber, DocumentProvider.CLAIM_SUMMARY_TEMPLATE_ID);

    apiClaimTransition.claimTransitionBuilder(claimNumber).performRequest().is204NoBody();

    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimStatusWithWaiter(
            new ClaimStatusWithDate(SUBMITTED).withUpdateDate(LocalDate.now().toString()));
  }

  @Test(
      description =
          "Transit claim for the following countries: BE, FR, HS (all the required documents must be uploaded)",
      groups = "SMOKE")
  public void transitClaimWithRequiredDocument() {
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

    DocumentsUploadUtils.uploadAllRequiredDocuments(claimNumber, documentRequirements);

    apiClaimTransition.claimTransitionBuilder(claimNumber).performRequest().is204NoBody();

    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimStatusWithWaiter(
            new ClaimStatusWithDate(SUBMITTED).withUpdateDate(LocalDate.now().toString()));
  }

  @Test(
      description = "Transit claim with all required documents SNCF and SNCF member)",
      dataProvider = "isReimbursementFeeChangeFlag",
      dataProviderClass = PostClaimsData.class,
      groups = "SMOKE")
  public void transitClaimSNCFMember(boolean isReimbursementFeeChange) {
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

    DocumentsUploadUtils.uploadAllRequiredDocuments(claimNumber, documentRequirements);

    apiClaimTransition
        .claimTransitionBuilder(claimNumber)
        .isReimbursementFeeChange(isReimbursementFeeChange)
        .performRequest()
        .is204NoBody();

    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimStatusWithWaiter(
            new ClaimStatusWithDate(SUBMITTED).withUpdateDate(LocalDate.now().toString()));
  }
}
