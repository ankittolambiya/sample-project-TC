package com.allianz.ta.vega.claims.search;

import static com.allianz.ta.vega.data.GetClaimsData.BANK_ACCOUNT_STATUS;
import static com.allianz.ta.vega.data.GetClaimsData.BIC_OR_LOCAL_BANK_CODE;
import static com.allianz.ta.vega.data.GetClaimsData.BIRTH_DATE;
import static com.allianz.ta.vega.data.GetClaimsData.BOOKING_TYPE;
import static com.allianz.ta.vega.data.GetClaimsData.CITY;
import static com.allianz.ta.vega.data.GetClaimsData.CLAIM_STATUS_CODES;
import static com.allianz.ta.vega.data.GetClaimsData.COUNTRY_CODE;
import static com.allianz.ta.vega.data.GetClaimsData.EMAIL;
import static com.allianz.ta.vega.data.GetClaimsData.EVENT_CODES;
import static com.allianz.ta.vega.data.GetClaimsData.EXT_CONTRACT;
import static com.allianz.ta.vega.data.GetClaimsData.FIRST_NAME;
import static com.allianz.ta.vega.data.GetClaimsData.IBAN_OR_LOCAL_ACCOUNT_NUMBER;
import static com.allianz.ta.vega.data.GetClaimsData.INT_CONTRACT;
import static com.allianz.ta.vega.data.GetClaimsData.LAST_NAME;
import static com.allianz.ta.vega.data.GetClaimsData.PAYMENT_STATUS;
import static com.allianz.ta.vega.data.GetClaimsData.PHONE_NUMBER;
import static com.allianz.ta.vega.data.GetClaimsData.POST_CODE;
import static com.allianz.ta.vega.data.GetClaimsData.STREET;
import static com.allianz.ta.vega.data.GetClaimsData.STREET_NUMBER;
import static com.allianz.ta.vega.data.GetClaimsData.TENANT;
import static com.allianz.ta.vega.data.GetClaimsData.getClaimStatusCodesItems;
import static com.allianz.ta.vega.data.constants.ContractNumberType.EXT;
import static com.allianz.ta.vega.data.constants.ContractNumberType.INT;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.StringUtils.generateRandomStringOnlyDigits;

import com.allianz.ta.vega.data.GetClaimsData;
import com.allianz.ta.vega.data.constants.ClaimStatusCodes;
import com.allianz.ta.vega.requests.SearchClaimsRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.ListUtils;
import org.testng.annotations.Test;

public class PostSearchClaimsTest {

  private final SearchClaimsRequest api = new TravelClaimsApiProvider().getSearchClaimsRequest();

  @Test(description = "Search claims by EXT contract number")
  public void searchClaimsByExtContractNumberTest() {
    api.builder()
        .contractNumber(EXT_CONTRACT)
        .contractNumberType(EXT.name())
        .performRequest()
        .is200WithSuccessScheme()
        .checkContractNumbers(EXT_CONTRACT, INT_CONTRACT);
  }

  @Test(description = "Search claims by default contract number type")
  public void searchClaimsByDefaultTypeContractNumberTest() {
    api.builder()
        .contractNumber(EXT_CONTRACT)
        .performRequest()
        .is200WithSuccessScheme()
        .checkContractNumbers(EXT_CONTRACT, INT_CONTRACT);
  }

  @Test(description = "Search claims by INT contract number type and bpContractNumber")
  public void searchClaimsByDefaultTypeBpContractNumberTest() {
    api.builder()
        .contractNumber(INT_CONTRACT)
        .bpContractNumber(EXT_CONTRACT)
        .contractNumberType(INT.name())
        .performRequest()
        .is200WithSuccessScheme()
        .checkAllClaimsMatchesContractNumber(INT_CONTRACT);
  }

  @Test(description = "Search claims by INT contract number")
  public void searchClaimsByIntContractNumberTest() {
    api.builder()
        .contractNumber(INT_CONTRACT)
        .contractNumberType(INT.name())
        .performRequest()
        .is200WithSuccessScheme();
  }

  @Test(description = "Search claims with bpContractNumber only")
  public void searchClaimsByBpContractNumberTest() {
    api.builder()
        .bpContractNumber(EXT_CONTRACT)
        .performRequest()
        .is200WithSuccessScheme()
        .checkAllClaimsMatchesContractNumber(INT_CONTRACT);
  }

  @Test(description = "Search claims with non-existing bpContractNumber")
  public void searchClaimsByNonExistingBpContractNumberTest() {
    api.builder()
        .contractNumber(INT_CONTRACT)
        .bpContractNumber(generateRandomString(15))
        .contractNumberType(INT.name())
        .performRequest()
        .is200WithSuccessScheme()
        .checkIsEmpty();
  }

  @Test(description = "Search claims with non-existent contract number")
  public void searchClaimsWithNonExistentContractNumberTest() {
    api.builder()
        .contractNumber(GetClaimsData.NON_EXISTENT_CONTRACT_NUMBER)
        .performRequest()
        .is200WithSuccessScheme()
        .checkIsEmpty();
  }

  @Test(
      description = "Search claims by firstName, lastName and non-functionally required parameter")
  public void searchClaimsByFirstNameLastNameNonFunctionallyRequiredParameterTest() {
    api.builder()
        .firstName(FIRST_NAME)
        .lastName(LAST_NAME)
        .birthDate(BIRTH_DATE)
        .performRequest()
        .is200WithSuccessScheme()
        .checkNotEmpty();
  }

  @Test(description = "Search claims by all fields")
  public void searchClaimsByAllFieldsTest() {
    api.builder()
        .contractNumber(INT_CONTRACT)
        .bpContractNumber(EXT_CONTRACT)
        .contractNumberType(INT.name())
        .firstName(FIRST_NAME)
        .lastName(LAST_NAME)
        .birthDate(BIRTH_DATE)
        .email(EMAIL)
        .phoneNumber(PHONE_NUMBER)
        .countryCode(COUNTRY_CODE)
        .postCode(POST_CODE)
        .city(CITY)
        .street(STREET)
        .streetNumber(STREET_NUMBER)
        .iban(IBAN_OR_LOCAL_ACCOUNT_NUMBER)
        .bic(BIC_OR_LOCAL_BANK_CODE)
        .bankAccountStatus(BANK_ACCOUNT_STATUS)
        .tenant(TENANT)
        .periodInMonths("100")
        .performRequest()
        .is200WithSuccessScheme()
        .checkNotEmpty();
  }

  @Test(description = "Search claims by firstName, lastName + email, phoneNumber, birthDate")
  public void searchClaimsByEmailPhoneBirthDateFieldsTest() {
    api.builder()
        .firstName(FIRST_NAME)
        .lastName(LAST_NAME)
        .birthDate(BIRTH_DATE)
        .email(EMAIL)
        .phoneNumber(PHONE_NUMBER)
        .performRequest()
        .is200WithSuccessScheme()
        .checkNotEmpty();
  }

  @Test(
      description =
          "Search claims by firstName, lastName + countryCode, postCode, city, street, streetNumber")
  public void searchClaimsByAddressFieldsTest() {
    api.builder()
        .firstName(FIRST_NAME)
        .lastName(LAST_NAME)
        .countryCode(COUNTRY_CODE)
        .postCode(POST_CODE)
        .city(CITY)
        .street(STREET)
        .streetNumber(STREET_NUMBER)
        .performRequest()
        .is200WithSuccessScheme()
        .checkNotEmpty();
  }

  @Test(description = "Search claims by firstName, lastName + iban, bic, bankAccountStatus")
  public void searchClaimsByIBANFieldsTest() {
    api.builder()
        .firstName(FIRST_NAME)
        .lastName(LAST_NAME)
        .iban(IBAN_OR_LOCAL_ACCOUNT_NUMBER)
        .bic(BIC_OR_LOCAL_BANK_CODE)
        .bankAccountStatus(BANK_ACCOUNT_STATUS)
        .performRequest()
        .is200WithSuccessScheme()
        .checkNotEmpty();
  }

  @Test(
      description =
          "Search claims by firstName, lastName + localAccountNumber, localBankCode, bankAccountStatus")
  public void searchClaimsByLocalBankAccountFieldsTest() {
    api.builder()
        .firstName(FIRST_NAME)
        .lastName(LAST_NAME)
        .localAccountNumber(IBAN_OR_LOCAL_ACCOUNT_NUMBER)
        .localBankCode(BIC_OR_LOCAL_BANK_CODE)
        .bankAccountStatus(BANK_ACCOUNT_STATUS)
        .performRequest()
        .is200WithSuccessScheme()
        .checkNotEmpty();
  }

  @Test(
      description =
          "Search claims by firstName, lastName + eventCode, bookingType, paymentStatuses")
  public void searchClaimsByEventBookingPaymentFieldsTest() {
    String eventCode = ListUtils.getRandomObject(EVENT_CODES);

    api.builder()
        .firstName(FIRST_NAME)
        .lastName(LAST_NAME)
        .eventCode(eventCode)
        .paymentStatuses(new String[] {PAYMENT_STATUS})
        .bookingTypes(new String[] {BOOKING_TYPE})
        .performRequest()
        .is200WithSuccessScheme()
        .checkAllClaimsMatchTheEventCode(eventCode);
  }

  @Test(description = "Search claims by firstName, lastName + claimStatusCodes")
  public void searchClaimsByClaimStatusCodesFieldTest() {
    ClaimStatusCodes claimStatusCode = ListUtils.getRandomObject(CLAIM_STATUS_CODES);

    api.builder()
        .firstName(FIRST_NAME)
        .lastName(LAST_NAME)
        .claimStatusCodes(new String[] {claimStatusCode.name()})
        .performRequest()
        .is200WithSuccessScheme()
        .checkAllClaimsMatchTheClaimStatusCode(claimStatusCode);
  }

  @Test(description = "GET claims by fields with max values")
  public void getClaimsByFieldsMaxValuesTest() {
    api.builder()
        .firstName(generateRandomString(65))
        .lastName(generateRandomString(128))
        .email(
            "TestTestTestTestTestTestTestTestTestTestTestTestTest123@emailemailemailemailemailemailemailemail.com")
        .phoneNumber(generateRandomStringOnlyDigits(100))
        .postCode(generateRandomString(10))
        .city(generateRandomString(60))
        .street(generateRandomString(79))
        .streetNumber(generateRandomString(10))
        .iban(generateRandomString(34))
        .bic(generateRandomString(11))
        .periodInMonths("1200")
        .eventCode(generateRandomString(5))
        .paymentStatuses(new String[] {"AAA", "BBB", "CCC", "DDD", "EEE"})
        .bookingTypes(new String[] {"AA", "BB", "CC", "DD", "EE"})
        .claimStatusCodes(getClaimStatusCodesItems(5))
        .performRequest()
        .is200WithSuccessScheme();
  }
}
