package com.allianz.ta.vega.assessmentdetails.post;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE031;
import static com.allianz.ta.vega.data.PutAssessmentDetailsData.VALID_AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.AssessmentDetailsParameters.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.AssessmentDetailsParameters.STATUS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.PostAssessmentDetailsData;
import com.allianz.ta.vega.data.constants.AssessmentDetailsStatus;
import com.allianz.ta.vega.models.assessmentdetails.post.PostAssessmentDetailsRequestModel;
import com.allianz.ta.vega.requests.PostAssessmentDetailsRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.StringUtils;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

public class PostAssessmentDetailsNegativeTest {
  private final PostAssessmentDetailsRequest api =
      new TravelClaimsApiProvider().getPostAssessmentDetailsRequest();

  @Test(
      description = "Check error response when a required parameter is missing",
      dataProvider = "getRequiredFields",
      dataProviderClass = PostAssessmentDetailsData.class)
  public void requiredParameterMissing(String field) {
    PostAssessmentDetailsRequestModel requestModel = PostAssessmentDetailsData.getRequestModel();
    String requestBody = JsonUtils.serialize(requestModel);
    String modifiedBody = JsonUtils.removeFieldByJsonPath(requestBody, field);

    api.postAssessmentDetails(modifiedBody, VALID_AZ_CLAIM_NUMBER)
        .is400WithErrorScheme()
        .consistOfErrors(error(CE003).requiredParameter(field));
  }

  @Test(
      description = "Check error response when 'azClaimNumber' length is invalid",
      dataProvider = "getInvalidAzClaimNumber",
      dataProviderClass = PostAssessmentDetailsData.class)
  public void azClaimNumberInvalidLength(String azClaimNumber, String validationRule) {
    PostAssessmentDetailsRequestModel requestModel = PostAssessmentDetailsData.getRequestModel();
    String requestBody = JsonUtils.serialize(requestModel);

    api.postAssessmentDetails(requestBody, azClaimNumber)
        .is400WithErrorScheme()
        .consistOfErrors(
            error(CE004).invalidParameter(AZ_CLAIM_NUMBER).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when the field value length is < min length",
      dataProvider = "getFieldsWithLessThanMinLength",
      dataProviderClass = PostAssessmentDetailsData.class)
  public void minLengthTest(String field, int length) {
    PostAssessmentDetailsRequestModel requestModel = PostAssessmentDetailsData.getRequestModel();
    String requestBody = JsonUtils.serialize(requestModel);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, field, StringUtils.generateRandomString(length));

    api.postAssessmentDetails(modifiedBody, VALID_AZ_CLAIM_NUMBER)
        .is400WithErrorScheme()
        .consistOfErrors(
            error(CE004)
                .invalidParameter(field)
                .validationRule(String.format(VR_MIN_LENGTH, length + 1)));
  }

  @Test(
      description =
          "Check error response when unsupported value is submitted in the 'status' property")
  public void unsupportedValueTest() {
    PostAssessmentDetailsRequestModel requestModel = PostAssessmentDetailsData.getRequestModel();
    String requestBody = JsonUtils.serialize(requestModel);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, STATUS, "QQ");

    api.postAssessmentDetails(modifiedBody, VALID_AZ_CLAIM_NUMBER)
        .is400WithErrorScheme()
        .consistOfErrors(
            error(CE014)
                .invalidParameter(STATUS)
                .supportedValues(AssessmentDetailsStatus.values()));
  }

  @Test(description = "Check error response when claim is not found")
  public void claimNotFoundTest() {
    PostAssessmentDetailsRequestModel requestModel = PostAssessmentDetailsData.getRequestModel();
    String requestBody = JsonUtils.serialize(requestModel);

    api.postAssessmentDetails(requestBody, "00000000000")
        .is404WithErrorScheme()
        .consistOfErrors(error(CE019).invalidParameter(AZ_CLAIM_NUMBER));
  }

  @Test(description = "Check error response when no body is submitted")
  public void noBodyTest() {
    api.postAssessmentDetails("", VALID_AZ_CLAIM_NUMBER)
        .is400WithErrorScheme()
        .consistOfError(error(CE002));
  }

  @Test(description = "Check error response when unsupported Content-type is submitted")
  public void unsupportedContentTypeTest() {
    PostAssessmentDetailsRequestModel requestModel = PostAssessmentDetailsData.getRequestModel();
    String requestBody = JsonUtils.serialize(requestModel);
    api.postAssessmentDetails(requestBody, VALID_AZ_CLAIM_NUMBER, ContentType.HTML)
        .is415WithErrorScheme()
        .consistOfErrors(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }

  @Test(description = "Check error response when general syntax error")
  public void generalSyntaxErrorTest() {
    api.postAssessmentDetails(",", VALID_AZ_CLAIM_NUMBER)
        .is400WithErrorScheme()
        .consistOfError(error(CE031));
  }
}
