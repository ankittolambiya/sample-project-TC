package com.allianz.ta.vega.documentrequirements.get;

import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE006;
import static com.allianz.ta.vega.data.constants.CountryOfResidence.getCountriesWithNoRequiredDocumentsNeeded;
import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.CLAIM_TYPE_CODE;
import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.COUNTRY_OF_RESIDENCE;
import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.DOCUMENT_TYPE;
import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.EVENT_CODE;
import static com.allianz.ta.vega.data.constants.TravelClaimsValidationRules.VR_DOCUMENT_TYPE_SHOULD_BE_SUBMITTED_ALONE;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.DocumentType;
import com.allianz.ta.vega.requests.DocumentRequirementsRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.ListUtils;
import org.testng.annotations.Test;

public class GetDocumentRequirementsNegativeTest {
  private final DocumentRequirementsRequest apiGetDocumentsRequirements =
      new TravelClaimsApiProvider().getDocumentRequirementsRequest();

  @Test(
      description = "Сheck error response when required query parameters are missed in request",
      groups = "SMOKE")
  public void missedRequiredParametersTest() {
    apiGetDocumentsRequirements
        .documentRequirementsBuilder()
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE006).requiredParameter(CLAIM_TYPE_CODE),
            error(CE006).requiredParameter(EVENT_CODE),
            error(CE006).requiredParameter(COUNTRY_OF_RESIDENCE),
            error(CE006).requiredParameter(CONTRACT_NUMBER),
            error(CE006).requiredParameter(DOCUMENT_TYPE));
  }

  @Test(
      description = "Сheck error response when documentType is not submitted alone",
      groups = "SMOKE")
  public void documentTypeParameterIsNotSubmittedAloneTest() {
    String requestBody =
        PostClaimsData.getRequestBodyByCountry(
            ListUtils.getRandomObject(getCountriesWithNoRequiredDocumentsNeeded()));

    apiGetDocumentsRequirements
        .documentRequirementsBuilder()
        .setFieldsFromBody(requestBody)
        .documentType(DocumentType.CLSUM)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE005).validationRule(VR_DOCUMENT_TYPE_SHOULD_BE_SUBMITTED_ALONE));
  }
}
