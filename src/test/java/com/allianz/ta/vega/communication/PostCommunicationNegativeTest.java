package com.allianz.ta.vega.communication;

import static com.allianz.constants.requestenums.ErrorCode.*;
import static com.allianz.ta.vega.data.PostCommunicationData.CLAIM_TEMPLATE_BLOCKED_BY_BU;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_KEEP_THE_TYPE_BOOLEAN;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_ARRAY_ITEMS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_ARRAY_ITEMS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MUST_NOT_CONTAIN_NULL_ITEMS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_RECIPIENT_ID_MUST_SPECIFIED;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_TEMPLATE_BLOCKED_BY_BU;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.ta.vega.data.constants.PostCommunicationParameters.ADDITIONAL_DOCUMENTS;
import static com.allianz.ta.vega.data.constants.PostCommunicationParameters.ASYNC;
import static com.allianz.ta.vega.data.constants.PostCommunicationParameters.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.PostCommunicationParameters.RECIPIENT_ID;
import static com.allianz.utils.JsonUtils.getFieldValueJsonPath;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.constants.ValidationRule;
import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.PostCommunicationData;
import com.allianz.ta.vega.requests.CommunicationRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.StringUtils;
import io.restassured.http.ContentType;
import java.util.stream.IntStream;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

public class PostCommunicationNegativeTest {
  private final CommunicationRequest api = new TravelClaimsApiProvider().getCommunicationRequest();
  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private TCCSteps tccSteps;
  private String azClaimNumber;
  private String recipientId;

  @BeforeTest
  public void prepareDataInDB() {
    tccSteps = new TCCSteps();
    String claimRequest = PostClaimsData.getRequestBodyAllFields(ICS);
    tccSteps.prepareDataInDB(claimRequest);
    azClaimNumber = apiClaims.postClaims(claimRequest).checkClaimIsCreated().getClaimNumber();
    recipientId = (String) getFieldValueJsonPath(claimRequest, "$.involvedPersons[0].personId");
  }

  @Test(
      description = "Check error response when azClaimNumber has an invalid length",
      dataProvider = "getInvalidAzClaimNumber",
      dataProviderClass = PostCommunicationData.class)
  public void azClaimNumberInvalidLengthTest(String azClaimNumber, String rule) {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE004).invalidParameter(AZ_CLAIM_NUMBER).validationRule(rule));
  }

  @Test(
      description = "Check error response when recipientId has invalid length",
      dataProvider = "getRecipientIdInvalidLength",
      dataProviderClass = PostCommunicationData.class)
  public void recipientIdHasInvalidLengthTest(String recipientId, String rule) {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .recipientId(recipientId)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE004).invalidParameter(RECIPIENT_ID).validationRule(rule));
  }

  @Test(description = "Check error response when claim is not found")
  public void claimIsNotFoundTest() {
    api.builder()
        .azClaimNumber("00000000000")
        .performRequest()
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(AZ_CLAIM_NUMBER));
  }

  @Test(description = "Check error response when template is blocked by the BU")
  public void templateBlockedByBuTest() {
    api.builder()
        .azClaimNumber(CLAIM_TEMPLATE_BLOCKED_BY_BU)
        .recipientId(recipientId)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE005).validationRule(VR_TEMPLATE_BLOCKED_BY_BU));
  }

  @Test(description = "Check error response when 'async' value is not a boolean")
  public void asyncValueIsNotABooleanTest() {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .async("123")
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004).invalidParameter(ASYNC).validationRule(VR_KEEP_THE_TYPE_BOOLEAN));
  }

  @Test(description = "Check error response when unsupported content-type provided")
  public void unsupportedContentTypeTest() {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .recipientId(recipientId)
        .contentType(ContentType.TEXT)
        .performRequest()
        .is415WithErrorScheme()
        .consistOfError(
            error(CE016).validationRule(ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE));
  }

  @Test(
      description = "Check error response when unsupported content-type provided",
      dataProvider = "getInvalidRecipientId",
      dataProviderClass = PostCommunicationData.class)
  public void invalidRecipientIdTest(String recipientId) {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .recipientId(recipientId)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE033).invalidParameter(RECIPIENT_ID));
  }

  @Test(description = "Check error response when recipientId must be specified for tenant")
  public void recipientIdMustBeSpecifiedTest() {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(error(CE005).validationRule(VR_RECIPIENT_ID_MUST_SPECIFIED));
  }

  @Test(
      description =
          "Check error response when additionalDocuments property contains an empty array")
  public void additionalDocumentsContainsEmptyArrayTest() {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .additionalDocuments()
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(ADDITIONAL_DOCUMENTS)
                .validationRule(String.format(VR_MIN_ARRAY_ITEMS, 1)));
  }

  @Test(
      description =
          "Check error response when additionalDocuments property contains string with more than 50 symbols")
  public void additionalDocumentNameExceededLengthTest() {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .additionalDocuments(StringUtils.generateRandomString(51))
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(String.format("%s[%d]", ADDITIONAL_DOCUMENTS, 0))
                .validationRule(String.format(VR_MAX_LENGTH, 50)));
  }

  @Test(
      description = "Check error response when additionalDocuments property contains nullable item")
  public void additionalDocumentsContainsNullItemTest() {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .additionalDocuments(StringUtils.generateRandomString(5), null)
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(ADDITIONAL_DOCUMENTS)
                .validationRule(String.format(VR_MUST_NOT_CONTAIN_NULL_ITEMS)));
  }

  @Test(
      description =
          "Check error response when additionalDocuments property contains more than 10 elements")
  public void additionalDocumentsArrayExceededSizeTest() {
    api.builder()
        .azClaimNumber(azClaimNumber)
        .recipientId(recipientId)
        .additionalDocuments(IntStream.range(0, 11).mapToObj(i -> "doc" + i).toArray(String[]::new))
        .performRequest()
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(ADDITIONAL_DOCUMENTS)
                .validationRule(String.format(VR_MAX_ARRAY_ITEMS, 10)));
  }
}
