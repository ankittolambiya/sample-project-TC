package com.allianz.ta.vega.payment;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_EMAIL;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE029;
import static com.allianz.constants.requestenums.ErrorCode.CE031;
import static com.allianz.constants.requestenums.ErrorCode.CE039;
import static com.allianz.ta.vega.data.GetClaimsData.VALID_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.PostPaymentData.UNSUPPORTED_CATEGORY;
import static com.allianz.ta.vega.data.PostPaymentData.UNSUPPORTED_CURRENCY;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_ISO_8601_FORMAT;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_KEEP_THE_TYPE_BOOLEAN;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_AMOUNT_VALUE;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MUST_BE_MULTIPLE_OF_FACTOR;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.AUTOMATIC_PAYMENT;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.CATEGORY;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.CURRENCY;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.EMAIL;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.PostPaymentData;
import com.allianz.ta.vega.requests.PaymentRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.StringUtils;
import io.restassured.http.ContentType;
import java.time.LocalDate;
import org.testng.annotations.Test;

public class PostPaymentNegativeTest {
  private final PaymentRequest paymentApi = new TravelClaimsApiProvider().getPaymentRequest();
  private final PaymentRequest paymentCustomCredentialsApi =
      new TravelClaimsApiProvider().getCustomCredentialsPaymentRequest();

  @Test(
      description = "Required property value is missing",
      dataProvider = "getRequiredFields",
      dataProviderClass = PostPaymentData.class)
  public void requiredPropertyMissingTest(String parameter) {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    requestBody = JsonUtils.removeFieldByJsonPath(requestBody, parameter);
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(error(CE003).requiredParameter(parameter));
  }

  @Test(
      description = "Invalid 'azClaimNumber' length test",
      dataProvider = "getInvalidAzClaimNumber",
      dataProviderClass = PostPaymentData.class)
  public void invalidAzClaimNumberLengthTest(String azClaimNumber, String validationRule) {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    paymentApi
        .postPayment(azClaimNumber, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004).invalidParameter(AZ_CLAIM_NUMBER).validationRule(validationRule));
  }

  @Test(
      description = "Invalid field's min. length (< 1 character)",
      dataProvider = "getInvalidMinLengthFields",
      dataProviderClass = PostPaymentData.class)
  public void invalidMinLengthTest(String parameter) {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    requestBody = JsonUtils.changeFieldValueJsonPath(requestBody, parameter, "");
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004)
                .invalidParameter(parameter)
                .validationRule(String.format(VR_MIN_LENGTH, 1)));
  }

  @Test(
      description = "DateTime fields are sent in the invalid format",
      dataProvider = "getDateTimeFields",
      dataProviderClass = PostPaymentData.class)
  public void dateTimeFieldsInvalidFormatTest(String parameter) {
    String requestBody = PostPaymentData.getPostPaymentAllFields();

    requestBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, parameter, LocalDate.now().toString());
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004).invalidParameter(parameter).validationRule(VR_ISO_8601_FORMAT));
  }

  @Test(description = "Email incorrect format")
  public void emailIncorrectFormatTest() {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    requestBody = JsonUtils.changeFieldValueJsonPath(requestBody, EMAIL, "email.com");
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(error(CE004).invalidParameter(EMAIL).validationRule(VALIDATION_RULE_EMAIL));
  }

  @Test(
      description = "Amount fields are provided with the negative values (< 0)",
      dataProvider = "getAmountFieldsMinValue",
      dataProviderClass = PostPaymentData.class)
  public void amountNegativeValueTest(String parameter) {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    requestBody = JsonUtils.changeFieldValueJsonPath(requestBody, parameter, -1);
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004).invalidParameter(parameter).validationRule(VR_MIN_AMOUNT_VALUE));
  }

  @Test(
      description = "Amount fields are provided with a factor NOT multiple of the factor 0.01",
      dataProvider = "getAmountFieldsMultipleOfFactor",
      dataProviderClass = PostPaymentData.class)
  public void AmountFieldsMultipleFactorTest(String parameter, double value) {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    requestBody = JsonUtils.changeFieldValueJsonPath(requestBody, parameter, value);
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004).invalidParameter(parameter).validationRule(VR_MUST_BE_MULTIPLE_OF_FACTOR));
  }

  @Test(
      description = "automaticPayment is not boolean",
      dataProvider = "getNonBooleanValues",
      dataProviderClass = PostPaymentData.class)
  public void automaticPaymentNotBooleanTest(Object newValue) {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    requestBody = JsonUtils.changeFieldValueJsonPath(requestBody, AUTOMATIC_PAYMENT, newValue);
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004)
                .invalidParameter(AUTOMATIC_PAYMENT)
                .validationRule(VR_KEEP_THE_TYPE_BOOLEAN));
  }

  @Test(description = "Currency provided with value not matching datalist")
  public void unsupportedCurrencyTest() {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, CURRENCY, UNSUPPORTED_CURRENCY);
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, modifiedBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(error(CE029).invalidParameter(CURRENCY));
  }

  @Test(description = "Unsupported category")
  public void unsupportedCategoryTest() {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    requestBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, String.format(CATEGORY, 0), UNSUPPORTED_CATEGORY);
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(
            error(CE014)
                .invalidParameter(String.format(CATEGORY, 0))
                .supportedValues(PostPaymentData.CATEGORY_SUPPORTED_VALUES));
  }

  @Test(description = "Currency incorrect format min 3 symbols")
  public void currencyMinLengthViolationTest() {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    requestBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, CURRENCY, StringUtils.generateRandomString(2));
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004)
                .invalidParameter(CURRENCY)
                .validationRule(String.format(VR_MIN_LENGTH, 3)));
  }

  @Test(description = "Currency incorrect format max 3 symbols")
  public void currencyMaxLengthViolationTest() {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    requestBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, CURRENCY, StringUtils.generateRandomString(4));
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004)
                .invalidParameter(CURRENCY)
                .validationRule(String.format(VR_MAX_LENGTH, 3)));
  }

  @Test(description = "azClaimNumber is not found")
  public void azClaimNumberNotFoundTest() {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    paymentApi
        .postPayment("00000000000", requestBody, ContentType.JSON)
        .is404WithErrorScheme()
        .containsErrors(error(CE019).invalidParameter(AZ_CLAIM_NUMBER));
  }

  @Test(
      description = "Money text label match is not found",
      dataProvider = "getMoneyTextLabelParameters",
      dataProviderClass = PostPaymentData.class)
  public void moneyTextLabelMatchNotFoundTest(String field) {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    requestBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, field, "Random text that won`t be found");
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is400WithErrorScheme()
        .containsErrors(error(CE029).invalidParameter(field));
  }

  @Test(description = "No body is sent in the request")
  public void noRequestBodyTest() {
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, "", ContentType.JSON)
        .is400WithErrorScheme()
        .containsError(error(CE002));
  }

  @Test(description = "Unsupported content-type header is provided")
  public void unsupportedContentTypeTest() {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.HTML)
        .is415WithErrorScheme()
        .containsErrors(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }

  @Test(description = "General JSON syntax error in the body")
  public void generalJSONSyntaxErrorTest() {
    paymentApi
        .postPayment(VALID_CLAIM_NUMBER, "{,}", ContentType.JSON)
        .is400WithErrorScheme()
        .containsError(error(CE031));
  }

  @Test(description = "header.applicationId does not match 'deepopinion'")
  public void incorrectHeaderApplicationIdTest() {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    paymentCustomCredentialsApi
        .postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON)
        .is403WithErrorScheme()
        .containsError(error(CE039));
  }
}
