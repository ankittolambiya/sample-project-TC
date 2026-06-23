package com.allianz.ta.vega.claims.get;

import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE006;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE038;
import static com.allianz.ta.vega.data.GetClaimsData.CUSTOMER_ID_TEST;
import static com.allianz.ta.vega.data.GetClaimsData.EXT_CONTRACT;
import static com.allianz.ta.vega.data.GetClaimsData.INT_CONTRACT;
import static com.allianz.ta.vega.data.GetClaimsData.NON_EXISTENT_VALID_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.GetClaimsData.X_CONTEXT_ID;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_CUSTOMER_ID_REQUIRED_FOR_X_CONTENT_ID;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MUST_BE_DEFINED_AS_REQUEST_HEADER;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_X_CONTENT_ID_REQUIRED_FOR_CUSTOMER_ID;
import static com.allianz.ta.vega.data.constants.ContractNumberType.EXT;
import static com.allianz.ta.vega.data.constants.GetClaimsParameters.BP_CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.GetClaimsParameters.CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.GetClaimsParameters.CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.GetClaimsParameters.CONTRACT_NUMBER_TYPE;
import static com.allianz.ta.vega.data.constants.GetClaimsParameters.CUSTOMER_ID;
import static com.allianz.ta.vega.data.constants.GetClaimsParameters.X_CONTEXT_ID_HEADER;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.GetClaimsData;
import com.allianz.ta.vega.data.constants.ContractNumberType;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.utils.StringUtils;
import org.testng.annotations.Test;

public class GetClaimNegativeTest {

  private final TravelClaimsClaimsRequest api = new TravelClaimsApiProvider().getClaimsRequest();

  @Test(
      description = "Check error response when contract number has invalid value",
      dataProvider = "getInvalidContractNumbers",
      dataProviderClass = GetClaimsData.class)
  public void invalidContractNumberTest(String type, String contract, String rule) {
    api.claimsBuilder()
        .contractNumber(contract)
        .contractNumberType(type)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(CONTRACT_NUMBER).validationRule(rule));
  }

  @Test(
      description = "Check error response when bpContractNumber has invalid value",
      dataProvider = "getInvalidBPContractNumbers",
      dataProviderClass = GetClaimsData.class)
  public void invalidBPContractNumberTest(String contract, String rule) {
    api.claimsBuilder()
        .bpContractNumber(contract)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(BP_CONTRACT_NUMBER).validationRule(rule));
  }

  @Test(description = "Check error response when contract number type has unsupported value")
  public void unsupportedContractNumberTypeTest() {
    api.claimsBuilder()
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
  public void noBPandContractNumberTypeTest() {
    api.claimsBuilder()
        .contractNumberType(EXT.name())
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE006).requiredParameter(CONTRACT_NUMBER));
  }

  @Test(description = "Check error response when no query parameters were provided")
  public void noQueryParametersTest() {
    api.claimsBuilder()
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE006).requiredParameter(CONTRACT_NUMBER),
            error(CE006).requiredParameter(BP_CONTRACT_NUMBER));
  }

  @Test(
      description =
          "Check error response when missing x-context-id header but customer id provided")
  public void missingXContextIdTest() {
    api.claimsBuilder()
        .contractNumber(INT_CONTRACT)
        .bpContractNumber(EXT_CONTRACT)
        .customerId(CUSTOMER_ID_TEST)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE005).validationRule(VR_X_CONTENT_ID_REQUIRED_FOR_CUSTOMER_ID));
  }

  @Test(
      description =
          "Check error response when missing x-context-id header and only customer id provided")
  public void onlyCustomerIdProvidedTest() {
    api.claimsBuilder()
        .customerId(CUSTOMER_ID_TEST)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE005).validationRule(VR_X_CONTENT_ID_REQUIRED_FOR_CUSTOMER_ID));
  }

  @Test(
      description =
          "Check error response when missing customer id but x-context-id header provided")
  public void missingCustomerIdTest() {
    api.claimsBuilder()
        .xContextId(X_CONTEXT_ID)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE006)
                .requiredParameter(CUSTOMER_ID)
                .validationRule(VR_CUSTOMER_ID_REQUIRED_FOR_X_CONTENT_ID));
  }

  @Test(description = "Check error response when x-context-id header has invalid value")
  public void xContextIdHasInvalidValueTest() {
    api.claimsBuilder()
        .customerId(CUSTOMER_ID_TEST)
        .xContextId(StringUtils.generateRandomString(30))
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE038)
                .invalidParameter(X_CONTEXT_ID_HEADER)
                .validationRule(VR_MUST_BE_DEFINED_AS_REQUEST_HEADER));
  }

  @Test(description = "Check error response when customerId has empty value")
  public void customerIdEmptyValueTest() {
    api.claimsBuilder()
        .customerId("")
        .xContextId(X_CONTEXT_ID)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(
            error(CE004)
                .invalidParameter(CUSTOMER_ID)
                .validationRule(String.format(VR_MIN_LENGTH, 1)));
  }

  @Test(
      description = "GET claims with invalid length of claim number",
      dataProvider = "getInvalidAzClaimNumber",
      dataProviderClass = GetClaimsData.class)
  public void getClaimsWithExceededClaimNumber(String azClaimNumber, String validationRule) {
    api.getClaimsByClaimNumber(azClaimNumber)
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(CLAIM_NUMBER).validationRule(validationRule));
  }

  @Test(description = "GET claims with non-existent claim number")
  public void getClaimsWithNonExistentClaimNumber() {
    api.getClaimsByClaimNumber(NON_EXISTENT_VALID_CLAIM_NUMBER)
        .is404WithErrorScheme()
        .containsError(error(CE019).invalidParameter(CLAIM_NUMBER));
  }
}
