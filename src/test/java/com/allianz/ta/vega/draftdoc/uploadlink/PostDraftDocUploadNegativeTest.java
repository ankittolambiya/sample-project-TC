package com.allianz.ta.vega.draftdoc.uploadlink;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_MAX_LENGTH;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE033;
import static com.allianz.ta.vega.data.DocumentProvider.DOCUMENT_MODEL_NON_EXISTING_TEMPLATE;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.UNSUPPORTED_EXTENSION;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.PostDraftDocUploadLinkData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkRequestModel;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelDraftDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.StringUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PostDraftDocUploadNegativeTest {

  private final TravelDraftDocumentRequest apiDocument =
      new TravelClaimsApiProvider().getDraftDocRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private final ContractCategory contractCategory = ICS;
  private final String claimsRequestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);

  @BeforeMethod(onlyForGroups = "withPrepareDB")
  public void prepareDB() {
    tccSteps.prepareDataInDB(claimsRequestBody);
  }

  @Test(
      description = "POST document upload link without required parameter",
      dataProvider = "getAllRequiredParameters",
      dataProviderClass = PostDraftDocUploadLinkData.class)
  public void withoutRequiredParameter(String requiredParameter) {
    String requestBody =
        JsonUtils.serialize(
            new DraftDocUploadLinkRequestModel(DOCUMENT_MODEL_NON_EXISTING_TEMPLATE));
    String modifiedBody = JsonUtils.removeFieldByJsonPath(requestBody, requiredParameter);

    apiDocument
        .postDraftDocUploadLink(modifiedBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(requiredParameter));
  }

  @Test(
      description = "POST draft-document upload link with empty required parameter",
      dataProvider = "getOnlyStringRequiredParameters",
      dataProviderClass = PostDraftDocUploadLinkData.class)
  public void withEmptyRequiredParameter(String requiredParameter) {
    String requestBody =
        JsonUtils.serialize(
            new DraftDocUploadLinkRequestModel(DOCUMENT_MODEL_NON_EXISTING_TEMPLATE));
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, requiredParameter, "");

    apiDocument
        .postDraftDocUploadLink(modifiedBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(requiredParameter));
  }

  @Test(description = "POST draft-document upload link with exceeded length of 'name' parameter")
  public void withExceededLengthOfNameParameter() {
    String requestBody =
        JsonUtils.serialize(
            new DraftDocUploadLinkRequestModel(
                DOCUMENT_MODEL_NON_EXISTING_TEMPLATE.withName(
                    StringUtils.generateRandomString(196))));

    apiDocument
        .postDraftDocUploadLink(requestBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("draftDocument.name")
                .validationRule(String.format(VALIDATION_RULE_MAX_LENGTH, 195)));
  }

  @Test(
      description =
          "POST draft-document upload link with invalid length of 'description' parameter",
      dataProvider = "getInvalidDescriptionLength",
      dataProviderClass = PostDraftDocUploadLinkData.class)
  public void withExceededLengthOfDescriptionParameter(String description, String validationRule) {
    String requestBody =
        JsonUtils.serialize(
            new DraftDocUploadLinkRequestModel(
                DOCUMENT_MODEL_NON_EXISTING_TEMPLATE.withDescription(description)));

    apiDocument
        .postDraftDocUploadLink(requestBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("draftDocument.description")
                .validationRule(validationRule));
  }

  @Test(
      description = "POST draft-document upload link with invalid documentSizeInBytes",
      dataProvider = "getInvalidDocumentSizeInBytes",
      dataProviderClass = PostDraftDocUploadLinkData.class)
  public void withInvalidDocumentSizeInBytes(String sizeInBytes, String validationRule) {
    String requestBody =
        JsonUtils.serialize(
            new DraftDocUploadLinkRequestModel(DOCUMENT_MODEL_NON_EXISTING_TEMPLATE));
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, "draftDocument.sizeInBytes", sizeInBytes);

    apiDocument
        .postDraftDocUploadLink(modifiedBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("draftDocument.sizeInBytes")
                .validationRule(validationRule));
  }

  @Test(
      groups = "withPrepareDB",
      description = "POST draft-document upload link with wrong document extension")
  public void withWrongExtension() {
    DraftDocUploadLinkRequestModel requestModel =
        new DraftDocUploadLinkRequestModel(
            DOCUMENT_MODEL_NON_EXISTING_TEMPLATE
                .withTemplateId(tccSteps.getTccResponseInformation().getDocumentTemplate())
                .withExtension(UNSUPPORTED_EXTENSION));

    apiDocument
        .postDraftDocUploadLink(requestModel)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005)
                .invalidParameter("draftDocument.extension")
                .validationRule("Must match an extension allowed in the document template"));
  }

  @Test(description = "POST draft-document upload link with non existing document template")
  public void withNonExistingTemplateDocument() {
    apiDocument
        .postDraftDocUploadLink(
            new DraftDocUploadLinkRequestModel(DOCUMENT_MODEL_NON_EXISTING_TEMPLATE))
        .is400WithErrorScheme()
        .consistOfError(error(CE033).invalidParameter("draftDocument.templateId"));
  }

  @AfterMethod(onlyForGroups = "withPrepareDB", alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
