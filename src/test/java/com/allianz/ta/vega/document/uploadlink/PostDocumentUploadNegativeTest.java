package com.allianz.ta.vega.document.uploadlink;

import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE033;
import static com.allianz.ta.vega.data.DocumentProvider.DOCUMENT_MODEL_NON_EXISTING_TEMPLATE;
import static com.allianz.ta.vega.data.PostUploadLinkData.NON_EXISTING_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.PostUploadLinkData.UNSUPPORTED_EXTENSION;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.ta.vega.data.constants.PostDocumentUploadLinkRequestFields.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.PostDocumentUploadLinkRequestFields.DOCUMENT_EXTENSION;
import static com.allianz.ta.vega.data.constants.PostDocumentUploadLinkRequestFields.DOCUMENT_SIZE_IN_BYTES;
import static com.allianz.ta.vega.data.constants.PostDocumentUploadLinkRequestFields.DOCUMENT_TEMPLATE_ID;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.PostUploadLinkData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkRequestModel;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.requests.TravelClaimsDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.JsonUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PostDocumentUploadNegativeTest {

  private final TravelClaimsDocumentRequest apiDocument =
      new TravelClaimsApiProvider().getDocumentRequest();
  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private final ContractCategory contractCategory = ICS;
  private final String claimsRequestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);

  @BeforeMethod(onlyForGroups = "withPrepareDB")
  public void prepareDB() {
    tccSteps.prepareDataInDB(claimsRequestBody);
  }

  @Test(
      description = "POST document upload link without required parameter",
      dataProvider = "getRequiredParameters",
      dataProviderClass = PostUploadLinkData.class)
  public void getDocumentUploadLinkWithoutRequiredParameter(String requiredParameter) {
    String requestBody =
        JsonUtils.serialize(
            new DocumentUploadLinkRequestModel(DOCUMENT_MODEL_NON_EXISTING_TEMPLATE));
    String modifiedBody = JsonUtils.removeFieldByJsonPath(requestBody, requiredParameter);

    apiDocument
        .postDocumentUploadLink(NON_EXISTING_CLAIM_NUMBER, modifiedBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(requiredParameter));
  }

  @Test(
      description = "POST document upload link with empty required parameter",
      dataProvider = "getRequiredStringParameters",
      dataProviderClass = PostUploadLinkData.class)
  public void getDocumentUploadLinkWithEmptyRequiredParameter(String requiredParameter) {
    String requestBody =
        JsonUtils.serialize(
            new DocumentUploadLinkRequestModel(DOCUMENT_MODEL_NON_EXISTING_TEMPLATE));
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, requiredParameter, "");

    apiDocument
        .postDocumentUploadLink(NON_EXISTING_CLAIM_NUMBER, modifiedBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(requiredParameter));
  }

  @Test(
      description = "POST document upload link with invalid azClaimNumber",
      dataProvider = "getInvalidAzClaimNumber",
      dataProviderClass = PostUploadLinkData.class)
  public void getDocumentUploadLinkWithInvalidAzClaimNumber(
      String azClaimNumber, String validationRule) {

    apiDocument
        .postDocumentUploadLink(
            azClaimNumber, new DocumentUploadLinkRequestModel(DOCUMENT_MODEL_NON_EXISTING_TEMPLATE))
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004).invalidParameter(AZ_CLAIM_NUMBER).validationRule(validationRule));
  }

  @Test(
      description = "POST document upload link with invalid documentSizeInBytes",
      dataProvider = "getInvalidDocumentSizeInBytes",
      dataProviderClass = PostUploadLinkData.class)
  public void getDocumentUploadLinkWithInvalidDocumentSizeInBytes(
      String sizeInBytes, String validationRule) {
    String requestBody =
        JsonUtils.serialize(
            new DocumentUploadLinkRequestModel(DOCUMENT_MODEL_NON_EXISTING_TEMPLATE));
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, DOCUMENT_SIZE_IN_BYTES, sizeInBytes);

    apiDocument
        .postDocumentUploadLink(NON_EXISTING_CLAIM_NUMBER, modifiedBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004).invalidParameter(DOCUMENT_SIZE_IN_BYTES).validationRule(validationRule));
  }

  @Test(
      groups = "withPrepareDB",
      description = "POST document upload link with wrong document extension")
  public void getDocumentUploadLinkWithWrongExtension() {
    DocumentUploadLinkRequestModel requestModel =
        new DocumentUploadLinkRequestModel(
            DOCUMENT_MODEL_NON_EXISTING_TEMPLATE
                .withTemplateId(tccSteps.getTccResponseInformation().getDocumentTemplate())
                .withExtension(UNSUPPORTED_EXTENSION));

    apiDocument
        .postDocumentUploadLink(NON_EXISTING_CLAIM_NUMBER, requestModel)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005)
                .invalidParameter(DOCUMENT_EXTENSION)
                .validationRule("Must match an extension allowed in the document template"));
  }

  @Test(
      groups = "withPrepareDB",
      description = "POST document upload link with non existing claim number")
  public void getDocumentUploadLinkWithNonExistingClaimNumber() {
    DocumentUploadLinkRequestModel requestModel =
        new DocumentUploadLinkRequestModel(
            DOCUMENT_MODEL_NON_EXISTING_TEMPLATE.withTemplateId(
                tccSteps.getTccResponseInformation().getDocumentTemplate()));

    apiDocument
        .postDocumentUploadLink(NON_EXISTING_CLAIM_NUMBER, requestModel)
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(AZ_CLAIM_NUMBER));
  }

  @Test(
      groups = "withPrepareDB",
      description = "POST document upload link with non existing document template")
  public void getDocumentUploadLinkWithNonExistingTemplateDocument() {
    String claimNumber = apiClaims.postClaims(claimsRequestBody).getClaimNumber();

    apiDocument
        .postDocumentUploadLink(
            claimNumber, new DocumentUploadLinkRequestModel(DOCUMENT_MODEL_NON_EXISTING_TEMPLATE))
        .is400WithErrorScheme()
        .consistOfError(error(CE033).invalidParameter(DOCUMENT_TEMPLATE_ID));
  }

  @AfterMethod(onlyForGroups = "withPrepareDB", alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
