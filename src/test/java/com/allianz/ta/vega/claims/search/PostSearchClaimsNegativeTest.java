package com.allianz.ta.vega.claims.search;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_COUNTRY_CODE_ISO;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_EMAIL;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.ValidationRule.VALIDATION_RULE_WRONG_FORMAT_DATE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE006;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.constants.requestenums.ErrorCode.CE029;
import static com.allianz.constants.requestenums.ErrorCode.CE031;
import static com.allianz.ta.vega.data.GetClaimsData.EXT_CONTRACT;
import static com.allianz.ta.vega.data.GetClaimsData.IBAN_OR_LOCAL_ACCOUNT_NUMBER;
import static com.allianz.ta.vega.data.GetClaimsData.getClaimStatusCodesItems;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_AT_LEAST_ONE_ADDITIONAL_PARAMETER_REQUIRED;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_KEEP_TYPE_INTEGER;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_ARRAY_ITEMS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_ARRAY_ITEMS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MUST_NOT_CONTAIN_NULL_ITEMS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_PARAMETERS_BELONG_TO_DIFFERENT_PAYMENT_METHODS;
import static com.allianz.ta.vega.data.constants.ContractNumberType.EXT;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.BANK_ACCOUNT_STATUS;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.BIC;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.BIRTH_DATE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.BOOKING_TYPES;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.BOOKING_TYPES_ARRAY;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.BP_CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.CITY;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.CLAIM_STATUS_CODES;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.CLAIM_STATUS_CODES_ARRAY;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.CONTRACT_NUMBER_TYPE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.COUNTRY_CODE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.EMAIL;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.EVENT_CODE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.FIRST_NAME;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.IBAN;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.LAST_NAME;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.LOCAL_ACCOUNT_NUMBER;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.LOCAL_BANK_CODE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.PAYMENT_STATUSES;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.PAYMENT_STATUSES_ARRAY;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.PERIOD_IN_MONTHS;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.PHONE_NUMBER;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.POST_CODE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.STREET;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.STREET_NUMBER;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.TENANT;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.GetClaimsData;
import com.allianz.ta.vega.data.constants.ClaimStatusCodes;
import com.allianz.ta.vega.data.constants.ClaimsTenant;
import com.allianz.ta.vega.data.constants.ContractNumberType;
import com.allianz.ta.vega.requests.SearchClaimsRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

public class PostSearchClaimsNegativeTest {

  private final SearchClaimsRequest api = new TravelClaimsApiProvider().getSearchClaimsRequest();

  @Test(
      description = "Check error response when contract number has invalid value",
      dataProvider = "getInvalidContractNumbers",
      dataProviderClass = GetClaimsData.class)
  public void invalidContractNumberTest(String type, String contract, String rule) {
    api.builder()
        .contractNumber(contract)
        .contractNumberType(type)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(CONTRACT_NUMBER).validationRule(rule));
  }

  @Test(
      description = "Check error response when bpContractNumber has invalid value",
      dataProvider = "getInvalidBPContractNumbersSearchClaims",
      dataProviderClass = GetClaimsData.class)
  public void invalidBPContractNumberTest(String contract, String rule) {
    api.builder()
        .bpContractNumber(contract)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(BP_CONTRACT_NUMBER).validationRule(rule));
  }

  @Test(description = "Check error response when contract number type has unsupported value")
  public void unsupportedContractNumberTypeTest() {
    api.builder()
        .contractNumber(EXT_CONTRACT)
        .contractNumberType("external")
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(CONTRACT_NUMBER_TYPE)
                .supportedValues(ContractNumberType.values()));
  }

  @Test(
      description =
          "Check error response when contract number and bpContractNumber are not specified")
  public void noBpAndContractNumberTypeTest() {
    api.builder()
        .contractNumberType(EXT.name())
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE006).requiredParameter(CONTRACT_NUMBER));
  }

  @Test(description = "Check error response when only firstName is submitted")
  public void onlyFirstNameIsSubmittedTest() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE006).requiredParameter(LAST_NAME),
            error(CE005).validationRule(VR_AT_LEAST_ONE_ADDITIONAL_PARAMETER_REQUIRED));
  }

  @Test(description = "Check error response when only lastName is submitted")
  public void onlyLastNameIsSubmittedTest() {
    api.builder()
        .lastName(GetClaimsData.LAST_NAME)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE006).requiredParameter(FIRST_NAME),
            error(CE005).validationRule(VR_AT_LEAST_ONE_ADDITIONAL_PARAMETER_REQUIRED));
  }

  @Test(description = "Check error response when firstName and lastName only submitted")
  public void onlyFirstNameAndLastNameSubmittedTest() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE005).validationRule(VR_AT_LEAST_ONE_ADDITIONAL_PARAMETER_REQUIRED));
  }

  @Test(
      description =
          "Check error response when firstName and a non-functionally required parameter submitted")
  public void onlyFirstNameAndNonFunctionallyRequiredParameterSubmittedTest() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .birthDate(GetClaimsData.BIRTH_DATE)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE006).requiredParameter(LAST_NAME));
  }

  @Test(
      description =
          "Check error response when lastName and a non-functionally required parameter submitted")
  public void onlyLastNameAndNonFunctionallyRequiredParameterSubmittedTest() {
    api.builder()
        .lastName(GetClaimsData.LAST_NAME)
        .birthDate(GetClaimsData.BIRTH_DATE)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE006).requiredParameter(FIRST_NAME));
  }

  @Test(description = "Check error response when no query parameters were provided")
  public void noQueryParametersTest() {
    api.builder()
        .body("{}")
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE006).requiredParameter(CONTRACT_NUMBER),
            error(CE006).requiredParameter(BP_CONTRACT_NUMBER),
            error(CE006).requiredParameter(FIRST_NAME),
            error(CE006).requiredParameter(LAST_NAME));
  }

  @Test(
      description =
          "Check error response when only a non-functionally required parameter is submitted")
  public void onlyNonFunctionallyRequiredParameterIsSubmittedTest() {
    api.builder()
        .birthDate(GetClaimsData.BIRTH_DATE)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE006).requiredParameter(CONTRACT_NUMBER),
            error(CE006).requiredParameter(BP_CONTRACT_NUMBER),
            error(CE006).requiredParameter(FIRST_NAME),
            error(CE006).requiredParameter(LAST_NAME));
  }

  @Test(
      description = "Check error response when firstName has an invalid length",
      dataProvider = "getFirstNameInvalidLength",
      dataProviderClass = GetClaimsData.class)
  public void getFirstNameInvalidLength(String firstNameInvalidLength, String validationRule) {
    api.builder()
        .firstName(firstNameInvalidLength)
        .lastName(GetClaimsData.LAST_NAME)
        .birthDate(GetClaimsData.BIRTH_DATE)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(FIRST_NAME).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when lastName has an invalid length",
      dataProvider = "getLastNameInvalidLength",
      dataProviderClass = GetClaimsData.class)
  public void getLastNameInvalidLength(String lastNameInvalidLength, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(lastNameInvalidLength)
        .birthDate(GetClaimsData.BIRTH_DATE)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(LAST_NAME).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when periodInMonths has an invalid value",
      dataProvider = "getPeriodInMonthsInvalidValues",
      dataProviderClass = GetClaimsData.class)
  public void periodInMonthsInvalidValue(String periodInMonthsInvalid, String validationRule) {
    api.builder()
        .contractNumber(EXT_CONTRACT)
        .periodInMonths(periodInMonthsInvalid)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004).invalidParameter(PERIOD_IN_MONTHS).validationRule(validationRule));
  }

  @Test(
      description =
          "Check error response when periodInMonths has a value of a different type (not integer)",
      dataProvider = "getPeriodInMonthsDifferentTypeValues",
      dataProviderClass = GetClaimsData.class)
  public void periodInMonthsDifferentType(String periodInMonthsInvalid) {
    api.builder()
        .contractNumber(EXT_CONTRACT)
        .periodInMonths(periodInMonthsInvalid)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004).invalidParameter(PERIOD_IN_MONTHS).validationRule(VR_KEEP_TYPE_INTEGER));
  }

  @Test(
      description = "Check error response when tenant has an unsupported value submitted",
      dataProvider = "getTenantUnsupportedValues",
      dataProviderClass = GetClaimsData.class)
  public void tenantUnsupportedValueSubmitted(String tenantUnsupportedValue) {
    api.builder()
        .contractNumber(EXT_CONTRACT)
        .tenant(tenantUnsupportedValue)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE014).invalidParameter(TENANT).supportedValues(ClaimsTenant.values()));
  }

  @Test(
      description = "Check error response when birthDate has a mismatch format value",
      dataProvider = "getBirthDateFormatMismatchValues",
      dataProviderClass = GetClaimsData.class)
  public void birthDateMismatchFormatTest(String birthDateMismatchValue) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .birthDate(birthDateMismatchValue)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(BIRTH_DATE)
                .validationRule(VALIDATION_RULE_WRONG_FORMAT_DATE));
  }

  @Test(
      description =
          "Check error response when no matches found in the datalist for bankAccountStatus")
  public void bankAccountStatusNoDatalistMatchFound() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .bankAccountStatus(generateRandomString(10))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE029).invalidParameter(BANK_ACCOUNT_STATUS));
  }

  @Test(description = "Check error response when no matches found in the datalist for countryCode")
  public void countryCodeNoDatalistMatchFound() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .countryCode("QQ")
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE029)
                .invalidParameter(COUNTRY_CODE)
                .validationRule(VALIDATION_RULE_COUNTRY_CODE_ISO));
  }

  @Test(
      description = "Check error response when email has an invalid length",
      dataProvider = "getInvalidEmailLength",
      dataProviderClass = GetClaimsData.class)
  public void emailInvalidLength(String email, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .email(email)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(EMAIL).validationRule(validationRule));
  }

  @Test(description = "Check error response when email has an invalid format")
  public void emailInvalidFormat() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .email("email.com")
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(EMAIL).validationRule(VALIDATION_RULE_EMAIL));
  }

  @Test(
      description = "Check error response when phoneNumber has an invalid length",
      dataProvider = "getInvalidPhoneNumberLength",
      dataProviderClass = GetClaimsData.class)
  public void phoneNumberInvalidLength(String phoneNumber, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .phoneNumber(phoneNumber)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(PHONE_NUMBER).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when countryCode has an invalid length",
      dataProvider = "getInvalidCountryCodeLength",
      dataProviderClass = GetClaimsData.class)
  public void countryCodeInvalidLength(String countryCode, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .countryCode(countryCode)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(COUNTRY_CODE).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when postCode has an invalid length",
      dataProvider = "getInvalidPostCodeLength",
      dataProviderClass = GetClaimsData.class)
  public void postCodeInvalidLength(String postCode, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .postCode(postCode)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(POST_CODE).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when city has an invalid length",
      dataProvider = "getInvalidCityLength",
      dataProviderClass = GetClaimsData.class)
  public void cityInvalidLength(String city, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .city(city)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(CITY).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when street has an invalid length",
      dataProvider = "getInvalidStreetLength",
      dataProviderClass = GetClaimsData.class)
  public void streetInvalidLength(String street, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .street(street)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(STREET).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when streetNumber has an invalid length",
      dataProvider = "getInvalidStreetNumberLength",
      dataProviderClass = GetClaimsData.class)
  public void streetNumberInvalidLength(String streetNumber, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .streetNumber(streetNumber)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(STREET_NUMBER).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when iban has an invalid length",
      dataProvider = "getInvalidIbanLength",
      dataProviderClass = GetClaimsData.class)
  public void ibanInvalidLength(String iban, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .iban(iban)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(IBAN).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when bic has an invalid length",
      dataProvider = "getInvalidBicLength",
      dataProviderClass = GetClaimsData.class)
  public void bicInvalidLength(String bic, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .bic(bic)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(BIC).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when localAccountNumber has an invalid length",
      dataProvider = "getInvalidLocalAccountNumberLength",
      dataProviderClass = GetClaimsData.class)
  public void localAccountNumberInvalidLength(String localAccountNumber, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .localAccountNumber(localAccountNumber)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004).invalidParameter(LOCAL_ACCOUNT_NUMBER).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when localBankCode has an invalid length",
      dataProvider = "getInvalidLocalBankCodeLength",
      dataProviderClass = GetClaimsData.class)
  public void localBankCodeInvalidLength(String localBankCode, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .localBankCode(localBankCode)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004).invalidParameter(LOCAL_BANK_CODE).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when eventCode has an invalid length",
      dataProvider = "getInvalidEventCodeLength",
      dataProviderClass = GetClaimsData.class)
  public void eventCodeInvalidLength(String eventCode, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .eventCode(eventCode)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(EVENT_CODE).validationRule(validationRule));
  }

  @Test(
      description = "Check error response when paymentStatuses item has an invalid length",
      dataProvider = "getInvalidPaymentStatusLength",
      dataProviderClass = GetClaimsData.class)
  public void paymentStatusesInvalidLength(String paymentStatus, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .paymentStatuses(new String[] {paymentStatus})
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(String.format(PAYMENT_STATUSES_ARRAY, 0))
                .validationRule(validationRule));
  }

  @Test(
      description = "Check error response when bookingTypes item has an invalid length",
      dataProvider = "getInvalidBookingTypesLength",
      dataProviderClass = GetClaimsData.class)
  public void bookingTypesInvalidLength(String bookingType, String validationRule) {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .bookingTypes(new String[] {bookingType})
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(String.format(BOOKING_TYPES_ARRAY, 0))
                .validationRule(validationRule));
  }

  @Test(
      description =
          "Check error response when payment parameters belong to different payment methods")
  public void paymentParametersBelongToDifferentPaymentMethods() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .iban(IBAN_OR_LOCAL_ACCOUNT_NUMBER)
        .localAccountNumber(IBAN_OR_LOCAL_ACCOUNT_NUMBER)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE005).validationRule(VR_PARAMETERS_BELONG_TO_DIFFERENT_PAYMENT_METHODS));
  }

  @Test(description = "Check error response when paymentStatuses array has < min. items")
  public void paymentStatusesLessThanMinItems() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .paymentStatuses(new String[] {})
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(PAYMENT_STATUSES)
                .validationRule(String.format(VR_MIN_ARRAY_ITEMS, 1)));
  }

  @Test(description = "Check error response when paymentStatuses array has > max. items")
  public void paymentStatusesMoreThanMaxItems() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .paymentStatuses(new String[] {"AAA", "BBB", "CCC", "DDD", "EEE", "FFF"})
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(PAYMENT_STATUSES)
                .validationRule(String.format(VR_MAX_ARRAY_ITEMS, 5)));
  }

  @Test(description = "Check error response when bookingTypes array has < min. items")
  public void bookingTypesLessThanMinItems() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .bookingTypes(new String[] {})
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(BOOKING_TYPES)
                .validationRule(String.format(VR_MIN_ARRAY_ITEMS, 1)));
  }

  @Test(description = "Check error response when bookingTypes array has > max. items")
  public void bookingTypesMoreThanMaxItems() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .bookingTypes(new String[] {"AA", "BB", "CC", "DD", "EE", "FF"})
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(BOOKING_TYPES)
                .validationRule(String.format(VR_MAX_ARRAY_ITEMS, 5)));
  }

  @Test(description = "Check error response when claimStatusCodes array has < min. items")
  public void claimStatusCodesLessThanMinItems() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .claimStatusCodes(new String[] {})
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(CLAIM_STATUS_CODES)
                .validationRule(String.format(VR_MIN_ARRAY_ITEMS, 1)));
  }

  @Test(description = "Check error response when claimStatusCodes array has > max. items")
  public void claimStatusCodesMoreThanMaxItems() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .claimStatusCodes(getClaimStatusCodesItems(6))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(CLAIM_STATUS_CODES)
                .validationRule(String.format(VR_MAX_ARRAY_ITEMS, 5)));
  }

  @Test(description = "Check error response when claimStatusCodes array has null items")
  public void claimStatusCodesNullItems() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .claimStatusCodes(new String[] {null})
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter(CLAIM_STATUS_CODES)
                .validationRule(VR_MUST_NOT_CONTAIN_NULL_ITEMS));
  }

  @Test(
      description =
          "Check error response when claimStatusCodes array has items with an unsupported value")
  public void claimStatusCodesUnsupportedValue() {
    api.builder()
        .firstName(GetClaimsData.FIRST_NAME)
        .lastName(GetClaimsData.LAST_NAME)
        .claimStatusCodes(new String[] {"QQ"})
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(String.format(CLAIM_STATUS_CODES_ARRAY, 0))
                .supportedValues(ClaimStatusCodes.values()));
  }

  @Test(description = "Check error response when empty request body provided")
  public void emptyRequestBodyTest() {
    api.builder().body("").performRequest().is400WithErrorScheme().containsError(error(CE002));
  }

  @Test(description = "Check error response when general syntax error provided")
  public void generalSyntaxErrorTest() {
    api.builder().body(",").performRequest().is400WithErrorScheme().containsError(error(CE031));
  }

  @Test(description = "Check error response when invalid content-type header provided")
  public void invalidContentTypeTest() {
    api.builder()
        .contentType(ContentType.XML)
        .contractNumber(EXT_CONTRACT)
        .performRequest()
        .is415WithErrorScheme()
        .containsError(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }
}
