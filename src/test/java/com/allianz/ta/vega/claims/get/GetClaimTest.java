package com.allianz.ta.vega.claims.get;

import static com.allianz.ta.vega.data.GetClaimsData.CLAIM_REFERENCED_CONTRACTS;
import static com.allianz.ta.vega.data.GetClaimsData.CLAIM_WITH_APPLICATION_CHANNEL_EMAIL;
import static com.allianz.ta.vega.data.GetClaimsData.CLAIM_WITH_APPLICATION_CHANNEL_UNDETERMINED_VALUE;
import static com.allianz.ta.vega.data.GetClaimsData.CLAIM_WITH_INVOLVED_CHILDREN;
import static com.allianz.ta.vega.data.GetClaimsData.CUSTOMER_ID_TEST;
import static com.allianz.ta.vega.data.GetClaimsData.EXT_CONTRACT;
import static com.allianz.ta.vega.data.GetClaimsData.INT_CONTRACT;
import static com.allianz.ta.vega.data.GetClaimsData.MIDAS_CONTRACT;
import static com.allianz.ta.vega.data.GetClaimsData.VALID_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.GetClaimsData.X_CONTEXT_ID;
import static com.allianz.ta.vega.data.constants.ContractNumberType.EXT;
import static com.allianz.ta.vega.data.constants.ContractNumberType.INT;
import static com.allianz.utils.StringUtils.generateRandomString;

import com.allianz.ta.vega.data.GetClaimsData;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import org.testng.annotations.Test;

public class GetClaimTest {

  private final TravelClaimsClaimsRequest api = new TravelClaimsApiProvider().getClaimsRequest();

  @Test(description = "GET claims by EXT contract number", groups = "SMOKE")
  public void getClaimsByExtContractNumberTest() {
    api.claimsBuilder()
        .contractNumber(EXT_CONTRACT)
        .contractNumberType(EXT.name())
        .performRequest()
        .is200WithSuccessScheme()
        .checkContractNumbers(EXT_CONTRACT, INT_CONTRACT);
  }

  @Test(description = "GET claims by default contract number type")
  public void getClaimsByDefaultTypeContractNumberTest() {
    api.claimsBuilder()
        .contractNumber(EXT_CONTRACT)
        .performRequest()
        .is200WithSuccessScheme()
        .checkContractNumbers(EXT_CONTRACT, INT_CONTRACT);
  }

  @Test(description = "GET claims by INT contract number type and bpContractNumber")
  public void getClaimsByDefaultTypeBpContractNumberTest() {
    api.claimsBuilder()
        .contractNumber(INT_CONTRACT)
        .bpContractNumber(EXT_CONTRACT)
        .contractNumberType(INT.name())
        .performRequest()
        .is200WithSuccessScheme()
        .checkAllClaimsMatchesContractNumber(INT_CONTRACT);
  }

  @Test(
      description =
          "GET claims from MIDAS backend when ABS backend parameters also provided (and ignored)")
  public void getClaimsFromMidasWhenAbsParametersAlsoProvidedTest() {
    api.claimsBuilder()
        .contractNumber(INT_CONTRACT)
        .bpContractNumber(EXT_CONTRACT)
        .customerId(CUSTOMER_ID_TEST)
        .xContextId(X_CONTEXT_ID)
        .contractNumberType(INT.name())
        .performRequest()
        .is200WithSuccessScheme()
        .checkAllClaimsMatchesContractNumber(MIDAS_CONTRACT);
  }

  @Test(description = "GET claims from MIDAS backend")
  public void getClaimsFromMidasTest() {
    api.claimsBuilder()
        .customerId(CUSTOMER_ID_TEST)
        .xContextId(X_CONTEXT_ID)
        .contractNumberType(INT.name())
        .performRequest()
        .is200WithSuccessScheme()
        .checkAllClaimsMatchesContractNumber(MIDAS_CONTRACT);
  }

  @Test(description = "GET claims by INT contract number")
  public void getClaimsByIntContractNumberTest() {
    api.claimsBuilder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.name())
        .performRequest()
        .is200WithSuccessScheme();
  }

  @Test(description = "GET claims with bpContractNumber only")
  public void getClaimsByBpContractNumberTest() {
    api.claimsBuilder()
        .bpContractNumber(EXT_CONTRACT)
        .performRequest()
        .is200WithSuccessScheme()
        .checkAllClaimsMatchesContractNumber(INT_CONTRACT);
  }

  @Test(description = "GET claims with non-existing bpContractNumber")
  public void getClaimsByNonExistingBpContractNumberTest() {
    api.claimsBuilder()
        .contractNumber(INT_CONTRACT)
        .bpContractNumber(generateRandomString(15))
        .contractNumberType(INT.name())
        .performRequest()
        .is200WithSuccessScheme()
        .checkIsEmpty();
  }

  @Test(description = "GET claims with non-existent contract number")
  public void getClaimsWithNonExistentContractNumberTest() {
    api.claimsBuilder()
        .contractNumber(GetClaimsData.NON_EXISTENT_CONTRACT_NUMBER)
        .performRequest()
        .is200WithSuccessScheme()
        .checkIsEmpty();
  }

  @Test(description = "GET claim with valid claim number", groups = "SMOKE")
  public void getClaimWithValidClaimNumberTest() {
    api.getClaimsByClaimNumber(VALID_CLAIM_NUMBER).is200WithSuccessScheme();
  }

  @Test(description = "GET claim with application channel A10", groups = "SMOKE")
  public void getClaimWithApplicationChannelEmailTest() {
    api.getClaimsByClaimNumber(CLAIM_WITH_APPLICATION_CHANNEL_EMAIL).is200WithSuccessScheme();
  }

  @Test(description = "GET claim with application channel Undetermined value", groups = "SMOKE")
  public void getClaimWithApplicationChannelUndeterminedValueTest() {
    api.getClaimsByClaimNumber(CLAIM_WITH_APPLICATION_CHANNEL_UNDETERMINED_VALUE)
        .is200WithSuccessScheme();
  }

  @Test(description = "GET claim with referenced contracts")
  public void getClaimWithReferencedContractsTest() {
    api.getClaimsByClaimNumber(CLAIM_REFERENCED_CONTRACTS).is200WithSuccessScheme();
  }

  @Test(description = "GET claim with involvedChildren")
  public void getClaimWithInvolvedChildrenTest() {
    api.getClaimsByClaimNumber(CLAIM_WITH_INVOLVED_CHILDREN).is200WithSuccessScheme();
  }
}
