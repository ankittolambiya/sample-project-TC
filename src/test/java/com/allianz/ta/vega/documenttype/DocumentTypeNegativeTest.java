package com.allianz.ta.vega.documenttype;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE029;
import static com.allianz.constants.requestenums.ErrorCode.CE031;
import static com.allianz.constants.requestenums.ErrorCode.CE039;
import static com.allianz.ta.vega.data.PostDocumentTypeData.AZ_CLAIM_NUMBER_EMPTY_DOCUMENTS;
import static com.allianz.ta.vega.data.PostDocumentTypeData.AZ_CLAIM_NUMBER_WITH_DOCUMENT;
import static com.allianz.ta.vega.data.PostDocumentTypeData.AZ_CLAIM_NUMBER_WITH_OUTGOING_DOCUMENT;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_OPERATION_ALLOWED_ONLY_FOR_INCOMING_DOCUMENTS;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.ta.vega.data.constants.PostDocumentTypeParameters.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.PostDocumentTypeParameters.DOCUMENT_ID;
import static com.allianz.ta.vega.data.constants.PostDocumentTypeParameters.DOCUMENT_TYPE;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.PostDocumentTypeData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.requests.*;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.JsonUtils;
import io.restassured.http.ContentType;
import org.testng.annotations.*;

public class DocumentTypeNegativeTest {
  ContractCategory contractCategory = ICS;
  private final TCCSteps tccSteps = new TCCSteps();
  private String claimNumber;
  private String documentId;
  private final UploadDocumentRequest uploadDocumentApi =
      new DocumentsApiProvider().getUploadDocumentRequest();
  private final DocumentTypeRequest documentTypeApi =
      new TravelClaimsApiProvider().getDocumentTypeRequest();
  private final DocumentTypeRequest documentTypeCustomCredApi =
      new TravelClaimsApiProvider().getDocumentTypeCustomCredentialsRequest();
  private final TravelClaimsClaimsRequest claimsApi =
      new TravelClaimsApiProvider().getClaimsRequest();

  @BeforeClass
  public void createClaimAndUploadDocument() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);
    claimNumber = claimsApi.postClaims(requestBody).getClaimNumber();
    uploadDocumentApi.uploadRandomTestDocumentWithWaiter(
        claimNumber, tccSteps.getTccResponseInformation().getDocumentTemplate());
    documentId = claimsApi.getClaimsByClaimNumber(claimNumber).getDocumentId();
  }

  @Test(
      description = "Incorrect app credentials - header.applicationId does not match 'deepopinion'")
  public void incorrectAppTest() {
    String body = PostDocumentTypeData.getDocumentTypeRequestBody();
    documentTypeCustomCredApi
        .postDocumentType(claimNumber, documentId, body, ContentType.JSON)
        .is403WithErrorScheme()
        .containsError(error(CE039));
  }

  @Test(description = "No body sent in the request")
  public void noRequestBodyTest() {
    documentTypeApi
        .postDocumentType(claimNumber, documentId, "", ContentType.JSON)
        .is400WithErrorScheme()
        .containsError(error(CE002));
  }

  @Test(description = "'Content-type' header is not 'application/json'")
  public void incorrectContentTypeTest() {
    String body = PostDocumentTypeData.getDocumentTypeRequestBody();
    documentTypeApi
        .postDocumentType(claimNumber, documentId, body, ContentType.HTML)
        .is415WithErrorScheme()
        .containsErrors(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }

  @Test(description = "documentType required property is missing")
  public void documentTypeMissingTest() {
    String body = PostDocumentTypeData.getDocumentTypeRequestBody();
    body = JsonUtils.removeFieldByJsonPath(body, DOCUMENT_TYPE);
    documentTypeApi
        .postDocumentType(claimNumber, documentId, body, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(error(CE003).requiredParameter(DOCUMENT_TYPE));
  }

  @Test(description = "Invalid documentType is submitted")
  public void invalidDocumentTypeTest() {
    String body = PostDocumentTypeData.getDocumentTypeRequestBody();
    body = JsonUtils.changeFieldValueJsonPath(body, DOCUMENT_TYPE, "INVTYPE");
    documentTypeApi
        .postDocumentType(claimNumber, documentId, body, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(error(CE029).invalidParameter(DOCUMENT_TYPE));
  }

  @Test(description = "General JSON syntax error")
  public void generalJsonSyntaxErrorTest() {
    documentTypeApi
        .postDocumentType(claimNumber, documentId, "{,}", ContentType.JSON)
        .is400WithErrorScheme()
        .containsError(error(CE031));
  }

  @Test(
      description = "Invalid azClaimNumber length",
      dataProvider = "getInvalidAzClaimNumberLength",
      dataProviderClass = PostDocumentTypeData.class)
  public void invalidAzClaimNumberLengthTest(String azClaimNumber, String validationRule) {
    String body = PostDocumentTypeData.getDocumentTypeRequestBody();
    documentTypeApi
        .postDocumentType(azClaimNumber, documentId, body, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004).invalidParameter(AZ_CLAIM_NUMBER).validationRule(validationRule));
  }

  @Test(description = "Invalid documentType length")
  public void invalidDocumentTypeLengthTest() {
    String body = PostDocumentTypeData.getDocumentTypeRequestBody();
    body = JsonUtils.changeFieldValueJsonPath(body, DOCUMENT_TYPE, "");
    documentTypeApi
        .postDocumentType(claimNumber, documentId, body, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004)
                .invalidParameter(DOCUMENT_TYPE)
                .validationRule(String.format(VR_MIN_LENGTH, 1)));
  }

  @Test(description = "No claims found")
  public void noClaimsFoundTest() {
    String body = PostDocumentTypeData.getDocumentTypeRequestBody();
    documentTypeApi
        .postDocumentType("00000000000", documentId, body, ContentType.JSON)
        .is404WithErrorScheme()
        .containsErrors(error(CE019).invalidParameter(AZ_CLAIM_NUMBER));
  }

  @Test(description = "Documents array is empty in the claim")
  public void documentsEmptyArrayTest() {
    String body = PostDocumentTypeData.getDocumentTypeRequestBody();
    documentTypeApi
        .postDocumentType(AZ_CLAIM_NUMBER_EMPTY_DOCUMENTS, documentId, body, ContentType.JSON)
        .is404WithErrorScheme()
        .containsErrors(error(CE019).invalidParameter(DOCUMENT_ID));
  }

  @Test(description = "Document submitted in the request is not present in the array of documents")
  public void documentNotPresentInArrayTest() {
    String body = PostDocumentTypeData.getDocumentTypeRequestBody();
    documentTypeApi
        .postDocumentType(AZ_CLAIM_NUMBER_WITH_DOCUMENT, documentId, body, ContentType.JSON)
        .is404WithErrorScheme()
        .containsErrors(error(CE019).invalidParameter(DOCUMENT_ID));
  }

  @Test(description = "Updating document type for the OUTGOING document")
  public void updatingOutgoingDocumentTypeTest() {
    String body = PostDocumentTypeData.getDocumentTypeRequestBody();
    documentTypeApi
        .postDocumentType(
            AZ_CLAIM_NUMBER_WITH_OUTGOING_DOCUMENT.get(AZ_CLAIM_NUMBER),
            AZ_CLAIM_NUMBER_WITH_OUTGOING_DOCUMENT.get(DOCUMENT_ID),
            body,
            ContentType.JSON)
        .is400WithErrorScheme()
        .containsError(
            error(CE005).validationRule(VR_OPERATION_ALLOWED_ONLY_FOR_INCOMING_DOCUMENTS));
  }

  @AfterClass(alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
