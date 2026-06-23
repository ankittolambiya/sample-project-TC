package com.allianz.ta.vega.claims.post;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_COUNTRY_CODE_ISO;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_DATE_IN_INTERVAL;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_MATCH_PATTERN;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_MAX_ARRAY_ITEMS;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_UNSUPPORTED_CLAIM_CONFIGURATION;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_WRONG_FORMAT_DATE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE029;
import static com.allianz.constants.requestenums.ErrorCode.CE032;
import static com.allianz.constants.requestenums.ErrorCode.CE033;
import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostClaimsData.PERSON_UNINSURED_UNDER_CONTRACT;
import static com.allianz.ta.vega.data.PostClaimsData.ROLES_ARRAY_LIMIT;
import static com.allianz.ta.vega.data.PostClaimsData.getRandomInvolvedPersonField;
import static com.allianz.ta.vega.data.PostClaimsData.getRandomInvolvedPersonRandomRolePath;
import static com.allianz.ta.vega.data.PostClaimsData.getRandomInvolvedPersonRelationship;
import static com.allianz.ta.vega.data.PostClaimsData.getRequestBodyAllFields;
import static com.allianz.ta.vega.data.PostClaimsData.getRequestBodyFraudNonUserTicketConsents;
import static com.allianz.ta.vega.data.PostClaimsData.getRequestBodyMissingParametersForDataPrivacy;
import static com.allianz.ta.vega.data.PostClaimsData.getRequestBodyMultipleObjects;
import static com.allianz.ta.vega.data.PostClaimsData.getRequestBodyOnlyRequiredFields;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.generateDraftDocUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_ITEM_OWNER_NOT_NATURAL_PERSON;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MUST_BE_INSURED_UNDER_CONTRACT;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MUST_CORRESPOND_TO_SNCF_CLAIMS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_SUB_COVERAGE_TYPE_CODE_MUST_BE_COVERED;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_UNSUPPORTED_DRAFT_DOCUMENT;
import static com.allianz.ta.vega.data.constants.ContractCategory.OP;
import static com.allianz.ta.vega.data.constants.GetClaimsParameters.CONTRACT_NUMBER_TYPE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.APPLICATION_CHANNEL;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.BP_CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.COUNTRY_CODE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.COUNTRY_OF_RESIDENCE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.EVENT_DATE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.FORM_CLAIM_AMOUNT_AMOUNT;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.FORM_TRIP;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INSURED_LUGGAGE_ITEM_OWNER;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INVOLVED_PERSON_ID;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INVOLVED_PERSON_ROLES;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.PAYMENT_METHOD;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.SUB_COVERAGE_TYPE_CODE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.TRAVELERS_PERSON_ID;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.TRAVELERS_TRIP_SEGMENT_ID;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ApplicationChannel;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.data.constants.ContractNumberType;
import com.allianz.ta.vega.data.constants.CountryOfResidence;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.data.constants.PaymentMethod;
import com.allianz.ta.vega.data.constants.Relationship;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkRequestModel;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.requests.TravelDraftDocumentRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.ta.vega.verifications.PostClaimsVerification;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.annotations.SkipFactoryTest;
import io.qameta.allure.testng.TestInstanceParameter;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.RandomUtils;
import org.testng.annotations.*;

public class PostClaimsNegativeTest {

  private final TravelClaimsClaimsRequest api = new TravelClaimsApiProvider().getClaimsRequest();
  private final TravelDraftDocumentRequest apiDocument =
      new TravelClaimsApiProvider().getDraftDocRequest();
  private final ThreadLocal<TCCSteps> tccSteps = new ThreadLocal<>();

  @TestInstanceParameter("Iteration")
  private final ContractCategory contractCategory;

  @Factory(dataProvider = "getContractCategoryInTest", dataProviderClass = PostClaimsData.class)
  public PostClaimsNegativeTest(ContractCategory contractCategory) {
    this.contractCategory = contractCategory;
  }

  @BeforeMethod(onlyForGroups = "withPrepareDB")
  public void init() {
    tccSteps.set(new TCCSteps());
  }

  @Test(description = "POST claims with empty body")
  public void claimsWithEmptyBody() {
    api.postClaims("").is400WithErrorScheme().containsError(error(CE002));
  }

  @Test(
      description = "POST claims with empty required parameters",
      dataProvider = "getRequiredNonEmptyFields",
      dataProviderClass = PostClaimsData.class)
  public void claimsWithEmptyRequiredParameter(String requiredField) {
    String requestBody = getRequestBodyMultipleObjects(contractCategory);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, requiredField, "");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE003).requiredParameter(requiredField));
  }

  @Test(
      description = "POST claims with missing required parameters",
      dataProvider = "getRequiredFields",
      dataProviderClass = PostClaimsData.class)
  public void claimsWithMissingRequiredParameter(String requiredField) {
    String requestBody = getRequestBodyMultipleObjects(contractCategory);
    String modifiedBody = JsonUtils.removeFieldByJsonPath(requestBody, requiredField);

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE003).requiredParameter(requiredField));
  }

  @Test(
      description = "POST claims with missing required parameters for Data Privacy",
      dataProvider = "getRequiredFieldsForDataPrivacy",
      dataProviderClass = PostClaimsData.class)
  public void claimsWithMissingRequiredParameterForDataPrivacy(String requiredField) {

    String requestBody = getRequestBodyMissingParametersForDataPrivacy(contractCategory);
    String modifiedBody = JsonUtils.removeFieldByJsonPath(requestBody, requiredField);

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE003).requiredParameter(requiredField));
  }

  @Test(
      description = "POST claims with exceeded length",
      dataProvider = "getExceededValues",
      dataProviderClass = PostClaimsData.class)
  public void claimsWithExceededLength(String requiredField, int maxValue, String rule) {
    String requestBody = getRequestBodyAllFields(contractCategory);
    String exceededValue = generateRandomString(maxValue + 1);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, requiredField, exceededValue);

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(requiredField)
                .validationRule(String.format(rule, maxValue)));
  }

  @Test(description = "POST claims when bpContractNumber has exceeded length")
  public void bpContractNumberHasExceededLengthTest() {
    String requestBody = getRequestBodyAllFields(OP);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, BP_CONTRACT_NUMBER, generateRandomString(31));

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(BP_CONTRACT_NUMBER)
                .validationRule(String.format(VR_MAX_LENGTH, 30)));
  }

  @Test(
      description = "Check error response when contract number has invalid value",
      dataProvider = "getInvalidContractNumbers",
      dataProviderClass = PostClaimsData.class)
  public void invalidContractNumberTest(String type, String contract) {
    String requestBody = getRequestBodyAllFields(contractCategory);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, Map.of("contractNumber", contract, "contractNumberType", type));

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(CONTRACT_NUMBER)
                .validationRule(VALIDATION_RULE_MATCH_PATTERN));
  }

  @Test(description = "Check error response when contract number type has unsupported value")
  public void unsupportedContractNumberTypeTest() {
    String requestBody = getRequestBodyAllFields(contractCategory);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, "contractNumberType", "internal");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(CONTRACT_NUMBER_TYPE)
                .supportedValues(ContractNumberType.values()));
  }

  @Test(description = "Check error response when payment method has unsupported value")
  public void unsupportedPaymentMethodTest() {
    String requestBody = getRequestBodyAllFields(contractCategory);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, PAYMENT_METHOD, "crypto");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE014).invalidParameter(PAYMENT_METHOD).supportedValues(PaymentMethod.values()));
  }

  @Test(description = "POST claims with misformatted date")
  public void claimsWithMisformattedDate() {
    String requestBody = getRequestBodyAllFields(contractCategory);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, EVENT_DATE, "10.10.2021");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(EVENT_DATE)
                .validationRule(VALIDATION_RULE_WRONG_FORMAT_DATE));
  }

  @Test(
      description = "POST claims invalid date",
      dataProvider = "getInvalidDates",
      dataProviderClass = PostClaimsData.class,
      groups = "withPrepareDB")
  public void claimsWithInvalidDate(String date) {
    String requestBody = getRequestBodyOnlyRequiredFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);

    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, EVENT_DATE, date);

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE005)
                .invalidParameter(EVENT_DATE)
                .validationRule(VALIDATION_RULE_DATE_IN_INTERVAL));
  }

  @Test(description = "POST claims with unsupported application channel")
  public void claimsWithUnsupportedApplicationChannel() {
    String requestBody = getRequestBodyAllFields(contractCategory);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, APPLICATION_CHANNEL, "QQ");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(APPLICATION_CHANNEL)
                .supportedValues(ApplicationChannel.values()));
  }

  @Test(description = "POST claims doesn't find contract")
  public void claimsNotFoundContract() {
    String requestBody = getRequestBodyAllFields(contractCategory);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, CONTRACT_NUMBER, "CLAATA100100135");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE033).invalidParameter(CONTRACT_NUMBER));
  }

  @Test(description = "POST claims with incorrect contract")
  public void claimsWithIncorrectContract() {
    String requestBody = getRequestBodyAllFields(contractCategory);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, CONTRACT_NUMBER, "QQQQQQQQQQQQQQQ");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE033).invalidParameter(CONTRACT_NUMBER));
  }

  @Test(description = "POST claims with incorrect country code")
  public void claimsWithIncorrectCountryCode() {
    String requestBody = getRequestBodyAllFields(contractCategory);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, COUNTRY_CODE, "QQ");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE029)
                .invalidParameter(COUNTRY_CODE)
                .validationRule(VALIDATION_RULE_COUNTRY_CODE_ISO));
  }

  @Test(description = "POST claims with incorrect country of residence")
  public void claimsWithUnsupportedCountryOfResidence() {
    String requestBody = getRequestBodyAllFields(contractCategory);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, COUNTRY_OF_RESIDENCE, "QQ");
    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(COUNTRY_OF_RESIDENCE)
                .supportedValues(CountryOfResidence.values()));
  }

  @Test(
      description = "POST claims with parameters that don't match with contract ones",
      dataProvider = "getParametersNotMatchWithContract",
      dataProviderClass = PostClaimsData.class)
  public void claimsParametersNotMatchWithContract(String field, String value) {
    String requestBody = getRequestBodyOnlyRequiredFields(contractCategory);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, field, value);

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE005).validationRule(VALIDATION_RULE_UNSUPPORTED_CLAIM_CONFIGURATION));
  }

  @Test(description = "POST claims with incorrect involved person role")
  public void claimsWithIncorrectInvolvedRole() {
    String requestBody = getRequestBodyMultipleObjects(contractCategory);
    String randomRolePath = getRandomInvolvedPersonRandomRolePath();
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, randomRolePath, "PH");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(randomRolePath)
                .supportedValues(PostClaimsData.getPersonRolesValidForRequest()));
  }

  @Test(description = "POST claims with empty involved person roles")
  public void claimsWithEmptyInvolvedRole() {
    String requestBody = getRequestBodyMultipleObjects(contractCategory);
    String randomRolesPath = getRandomInvolvedPersonField(INVOLVED_PERSON_ROLES);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, randomRolesPath, "[]");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE003).requiredParameter(randomRolesPath));
  }

  @Test(description = "POST claims response doesn't contain location header")
  public void claimsWithoutLocationHeader() {
    api.postClaims("").is400WithErrorScheme().checkHeaderLocationEmpty();
  }

  @Test(description = "POST claims form without required parameter", groups = "withPrepareDB")
  public void claimsFormWithoutRequiredParameter() {
    String requestBody = getRequestBodyAllFields(OP);
    tccSteps.get().prepareDataInDB(requestBody);

    String modifiedBody = JsonUtils.removeFieldByJsonPath(requestBody, FORM_TRIP);

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE003).requiredParameter("$." + FORM_TRIP));
  }

  @Test(description = "POST claims form with invalid parameter", groups = "withPrepareDB")
  public void claimsFormWithInvalidParameter() {
    String requestBody = getRequestBodyOnlyRequiredFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);

    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, FORM_CLAIM_AMOUNT_AMOUNT, "1001.0");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE032).invalidParameter("$." + FORM_CLAIM_AMOUNT_AMOUNT));
  }

  @Ignore
  @Test(description = "POST claims when business rule id is not found", groups = "withPrepareDB")
  public void claimsWhenBusinessRuleNotFound() {
    String requestBody = getRequestBodyAllFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody).clearBusinessRule();

    api.postClaims(requestBody).is503();
  }

  @Test(description = "POST claims with incorrect involved person relationship")
  public void claimsWithIncorrectRelationship() {
    String requestBody = getRequestBodyMultipleObjects(contractCategory);
    String randomRelationshipPath = getRandomInvolvedPersonRelationship();
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, randomRelationshipPath, "invalid");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(randomRelationshipPath)
                .supportedValues(Relationship.values()));
  }

  @Test(
      description = "POST claims with person doesn't insured under the contract",
      groups = "withPrepareDB")
  public void claimWithPersonNotUnderContract() {
    String requestBody = getRequestBodyOnlyRequiredFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);

    String randomPersonIdPath = String.format(INVOLVED_PERSON_ID, 0);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, randomPersonIdPath, PERSON_UNINSURED_UNDER_CONTRACT);

    PostClaimsVerification responseVerification = api.postClaims(modifiedBody);

    switch (contractCategory) {
      case ICS:
        responseVerification
            .is400WithErrorScheme()
            .containsError(
                error(CE005)
                    .invalidParameter(randomPersonIdPath)
                    .validationRule(VR_MUST_BE_INSURED_UNDER_CONTRACT));
        break;
      case OP:
        responseVerification
            .is201WithSuccessScheme()
            .checkHeaderLocationExist()
            .checkClaimIsCreated();
        break;
    }
  }

  @Test(description = "Check error response when parameter has not enough length value")
  public void parameterHasNotEnoughLengthValueTest() {
    String request = getRequestBodyAllFields(contractCategory);
    String modifiedRequest =
        JsonUtils.changeFieldValueJsonPath(request, SUB_COVERAGE_TYPE_CODE, "");

    api.postClaims(modifiedRequest)
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(SUB_COVERAGE_TYPE_CODE)
                .validationRule(String.format(VR_MIN_LENGTH, 1)));
  }

  /** create claims with draft document ids tests */
  @Test(
      description = "POST claims with invalid draft document Id",
      dataProvider = "getInvalidDraftDocumentId",
      dataProviderClass = PostClaimsData.class)
  public void claimsWithInvalidDraftDocumentId(String draftDocumentsId) {
    String requestBody = getRequestBodyMultipleObjects(contractCategory);
    String modifiedBody =
        JsonUtils.addFieldJsonPath(requestBody, "$.draftDocumentIds", List.of(draftDocumentsId));

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE033).invalidParameter("draftDocumentIds[0]"));
  }

  @Test(description = "POST claims with draft document id value is null")
  public void claimsWithDraftDocumentIdIsNull() {
    String requestBody = getRequestBodyMultipleObjects(contractCategory);
    String modifiedBody =
        JsonUtils.addFieldJsonPath(requestBody, "$.draftDocumentIds", List.of(""));
    modifiedBody = JsonUtils.changeFieldValueJsonPath(modifiedBody, "draftDocumentIds[0]", null);

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE033).invalidParameter("draftDocumentIds[0]"));
  }

  @Test(description = "POST claims with draft document was not uploaded", groups = "withPrepareDB")
  public void claimsWhenDraftDocumentNotUploaded() {
    String requestBody = getRequestBodyMultipleObjects(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);

    DocumentSample document = getRandomDoc();
    DraftDocUploadLinkRequestModel requestModel =
        generateDraftDocUploadLinkRequest(
            tccSteps.get().getTccResponseInformation().getDocumentTemplate(), document);

    String draftDocumentId =
        apiDocument
            .postDraftDocUploadLink(requestModel)
            .is201WithSuccessScheme()
            .getResponseModel()
            .getDraftDocumentId();

    String modifiedBody =
        JsonUtils.addFieldJsonPath(requestBody, "$.draftDocumentIds", List.of(draftDocumentId));

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(
            error(CE005)
                .invalidParameter("draftDocumentIds[0]")
                .validationRule(VR_UNSUPPORTED_DRAFT_DOCUMENT));
  }

  @Test(
      description = "POST claims when draft document not found",
      dataProvider = "getNotFoundDraftDocumentId",
      dataProviderClass = PostClaimsData.class)
  public void claimsWhenDraftDocumentNotFound(String draftDocumentsId) {
    String requestBody = getRequestBodyMultipleObjects(contractCategory);
    String modifiedBody =
        JsonUtils.addFieldJsonPath(requestBody, "$.draftDocumentIds", List.of(draftDocumentsId));

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE033).invalidParameter("draftDocumentIds[0]"));
  }

  @Test(
      description =
          "Check error message when provided insured luggage itemOwner is not a natural person",
      groups = "withPrepareDB")
  public void luggageItemOwnerIsNotNaturalPersonTest() {
    String requestBody = PostClaimsData.getRequestBodyInsuredLuggage(contractCategory);
    requestBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody,
            String.format(INSURED_LUGGAGE_ITEM_OWNER, RandomUtils.nextInt(0, 2)),
            "QQ");
    tccSteps.get().prepareDataInDB(requestBody);

    api.postClaims(requestBody)
        .is400WithErrorScheme()
        .containsError(error(CE005).validationRule(VR_ITEM_OWNER_NOT_NATURAL_PERSON));
  }

  @Test(
      description =
          "POST claims when claimTypeCode = ET when Fraud and NonUsedTicket consents are absent",
      dataProvider = "getFraudNonUsedTicketConsentsFields",
      dataProviderClass = PostClaimsData.class)
  @SkipFactoryTest
  public void createClaimWithFraudNonUsedTicketConsentsTest(String consentField) {
    String requestBody = getRequestBodyFraudNonUserTicketConsents();
    String modifiedBody = JsonUtils.removeFieldByJsonPath(requestBody, consentField);

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE003).requiredParameter("$." + consentField));
  }

  @Test(
      description =
          "POST claims when claimTypeCode = ET when Fraud and NonUsedTicket consents values are not boolean",
      dataProvider = "getFraudNonUsedTicketConsentsFields",
      dataProviderClass = PostClaimsData.class)
  @SkipFactoryTest
  public void createClaimWithFraudNonUsedTicketConsentsNotBooleanTest(String consentField) {
    String requestBody = getRequestBodyFraudNonUserTicketConsents();
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, consentField, "test");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .containsError(error(CE032).invalidParameter("$." + consentField));
  }

  @Test(description = "POST claims with exceeded roles array")
  public void casesWithMoreThenOneVehicleObject() {
    String request = getRequestBodyMultipleObjects(contractCategory);
    String randomRolesPath = getRandomInvolvedPersonField(INVOLVED_PERSON_ROLES);
    String modifiedRequest =
        JsonUtils.changeFieldValueJsonPath(
            request, randomRolesPath, PostClaimsData.getExceededRolesArray());

    api.postClaims(modifiedRequest)
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(randomRolesPath)
                .validationRule(String.format(VALIDATION_RULE_MAX_ARRAY_ITEMS, ROLES_ARRAY_LIMIT)));
  }

  @Test(
      description = "Check error response when subCoverageTypeCode not covered",
      groups = "withPrepareDB")
  public void subCoverageTypeCodeNotCoveredTest() {
    String request = getRequestBodyAllFields(contractCategory);
    String modifiedRequest =
        JsonUtils.changeFieldValueJsonPath(request, SUB_COVERAGE_TYPE_CODE, "QQ");
    tccSteps.get().prepareDataInDB(modifiedRequest);

    api.postClaims(modifiedRequest)
        .is400WithErrorScheme()
        .containsError(
            error(CE005)
                .invalidParameter(SUB_COVERAGE_TYPE_CODE)
                .validationRule(VR_SUB_COVERAGE_TYPE_CODE_MUST_BE_COVERED));
  }

  @Test(description = "Check error response when person Id is not correspond to SNCF claim")
  public void personIdIsNotCorrespondToSNCFTest() {
    String requestBody = PostClaimsData.getRequestBodySNCF();
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, String.format(TRAVELERS_PERSON_ID, 0), "QQ");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005)
                .invalidParameter(String.format(TRAVELERS_TRIP_SEGMENT_ID, 0, 0))
                .validationRule(VR_MUST_CORRESPOND_TO_SNCF_CLAIMS));
  }

  @Test(description = "Check error response when trip segment Id is not correspond to SNCF claim")
  public void tripSegmentIdIsNotCorrespondToSNCFTest() {
    String requestBody = PostClaimsData.getRequestBodySNCF();
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, String.format(TRAVELERS_TRIP_SEGMENT_ID, 0, 0), "QQ");

    api.postClaims(modifiedBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005)
                .invalidParameter(String.format(TRAVELERS_TRIP_SEGMENT_ID, 0, 0))
                .validationRule(VR_MUST_CORRESPOND_TO_SNCF_CLAIMS));
  }

  @AfterMethod(onlyForGroups = "withPrepareDB", alwaysRun = true)
  public void cleanDB() {
    tccSteps.get().clearDataInDB();
  }
}
