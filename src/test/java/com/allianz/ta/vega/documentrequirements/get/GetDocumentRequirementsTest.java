package com.allianz.ta.vega.documentrequirements.get;

import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.DOCUMENT_TYPE;
import static com.allianz.utils.ListUtils.getRandomObject;

import com.allianz.ta.vega.data.constants.DocumentType;
import com.allianz.ta.vega.requests.DocumentRequirementsRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.StringUtils;
import java.util.Arrays;
import org.testng.annotations.Test;

public class GetDocumentRequirementsTest {
  private final DocumentRequirementsRequest apiGetDocumentsRequirements =
      new TravelClaimsApiProvider().getDocumentRequirementsRequest();

  @Test(description = "Get documentRequirements by documentType", groups = "SMOKE")
  public void getDocumentRequirementsByDocumentTypeTest() {
    DocumentType randomDocumentType = getRandomObject(DocumentType.values());

    apiGetDocumentsRequirements
        .documentRequirementsBuilder()
        .documentType(randomDocumentType)
        .performRequest()
        .is200WithSuccessScheme()
        .checkAllDocumentTypesMatchesRequest(randomDocumentType);
  }

  @Test(
      description = "Check empty array received when invalid document type requested",
      groups = "SMOKE")
  public void getEmptyArrayWhenInvalidDocumentTypeProvidedTest() {
    DocumentRequirementsRequest.DocumentRequirementsBuilder documentRequirementsBuilder =
        apiGetDocumentsRequirements.documentRequirementsBuilder();

    documentRequirementsBuilder
        .getQueryParameters()
        .put(DOCUMENT_TYPE, StringUtils.generateRandomString(5));

    documentRequirementsBuilder.performRequest().is200WithSuccessScheme().checkIsEmpty();
  }

  @Test(
      description = "Check empty array received when more than 1 documentType requested",
      groups = "SMOKE")
  public void getEmptyArrayWhenMoreThanOneDocumentTypeProvidedTest() {

    DocumentRequirementsRequest.DocumentRequirementsBuilder documentRequirementsBuilder =
        apiGetDocumentsRequirements.documentRequirementsBuilder();

    documentRequirementsBuilder
        .getQueryParameters()
        .put(DOCUMENT_TYPE, Arrays.asList(DocumentType.CLSUM, DocumentType.DOE26));

    documentRequirementsBuilder.performRequest().is200WithSuccessScheme().checkIsEmpty();
  }
}
