package com.allianz.ta.vega.data;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimStatusCodes.DE;
import static com.allianz.ta.vega.data.constants.ClaimStatusCodes.IP;
import static com.allianz.ta.vega.data.constants.ClaimStatusCodes.PD;
import static com.allianz.ta.vega.data.constants.ClaimStatusCodes.SU;
import static com.allianz.ta.vega.data.constants.ClaimStatusCodes.UI;
import static com.allianz.ta.vega.data.constants.ClaimStatusCodes.WD;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAXIMUM_SIZE_VALUE;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MINIMUM_SIZE_VALUE;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ContractNumberType.EXT;
import static com.allianz.ta.vega.data.constants.ContractNumberType.INT;
import static com.allianz.utils.StringUtils.generateRandomString;

import com.allianz.constants.ValidationRule;
import com.allianz.ta.vega.data.constants.ClaimStatusCodes;
import com.allianz.ta.vega.data.constants.ClaimsTenant;
import com.allianz.utils.ListUtils;
import com.allianz.utils.StringUtils;
import java.util.*;
import java.util.stream.Collectors;
import org.testng.annotations.DataProvider;

public class GetClaimsData {

  public static final String EXT_CONTRACT = "CLAATA100000135";
  public static final String INT_CONTRACT = "OE392865110";
  public static final String TENANT = "OE";
  public static final String CLAIM_REFERENCED_CONTRACTS = "20254090751";
  public static final String CLAIM_WITH_INVOLVED_CHILDREN = "202600063529";
  public static final String VALID_CLAIM_NUMBER = "20234142724";
  public static final String CLAIM_WITH_APPLICATION_CHANNEL_EMAIL = "202600037722";
  public static final String CLAIM_WITH_APPLICATION_CHANNEL_UNDETERMINED_VALUE = "202600043380";
  public static final String SMPOP_CLAIM = "202600037175";
  public static final String CUSTOMER_ID_TEST = "Test921516";
  public static final String X_CONTEXT_ID = "5d846399-05d3-470d-959e-7c33aa3d2736";
  public static final String MIDAS_CONTRACT = "WEPCNOBF00000074";
  public static final String
      CLAIM_NUMBER_HAVING_ASSESSMENT_DETAIL_ID_AND_MASTER_CONTRACT_NUMBER_AS_NOT_NULL =
          "20254108033";
  public static final String
      CLAIM_NUMBER_HAVING_ASSESSMENT_DETAIL_ID_AND_MASTER_CONTRACT_NUMBER_AS_NULL = "20254085119";
  public static final String CLAIM_CONFIG_NOT_FOUND = "202600047057";
  public static final String NON_EXISTENT_CONTRACT_NUMBER = "CLAATA100000235";
  public static final String NON_EXISTENT_VALID_CLAIM_NUMBER = "30225051171";
  public static final String FIRST_NAME = "Erika";
  public static final String LAST_NAME = "Mustermann";
  public static final String BIRTH_DATE = "1977-08-21";
  public static final String EMAIL = "myoneclaimtest@allianz.at";
  public static final String PHONE_NUMBER = "+442055555534";
  public static final String COUNTRY_CODE = "DE";
  public static final String POST_CODE = "10115";
  public static final String CITY = "Berlin";
  public static final String STREET = "Linzerstrasse";
  public static final String STREET_NUMBER = "6";
  public static final String IBAN_OR_LOCAL_ACCOUNT_NUMBER = "NO8330001234567";
  public static final String BIC_OR_LOCAL_BANK_CODE = "NORWNOK1XXX";
  public static final String BANK_ACCOUNT_STATUS = "Active";
  public static final String BOOKING_TYPE = "SR";
  public static final String PAYMENT_STATUS = "AUS";
  public static final List<String> EVENT_CODES = List.of("XP072", "XP137", "XP138", "XP139");
  public static final List<ClaimStatusCodes> CLAIM_STATUS_CODES = List.of(SU, IP, UI, DE, PD, WD);

  public static String[] getClaimStatusCodesItems(int number) {
    List<String> claimStatusCodes =
        Arrays.stream(ClaimStatusCodes.values()).map(Enum::name).collect(Collectors.toList());
    Collections.shuffle(claimStatusCodes);
    return claimStatusCodes.stream().limit(number).toArray(String[]::new);
  }

  @DataProvider
  public static Object[][] getInvalidAzClaimNumber() {
    return new Object[][] {
      {generateRandomString(10), String.format(VALIDATION_RULE_MIN_LENGTH, 11)},
      {generateRandomString(13), String.format(VR_MAX_LENGTH, 12)}
    };
  }

  @DataProvider
  public static Object[][] getInvalidContractNumbers() {
    return new Object[][] {
      {INT.name(), generateRandomString(12), String.format(VR_MAX_LENGTH, 11)},
      {INT.name(), generateRandomString(10) + " ", ValidationRule.VALIDATION_RULE_MATCH_PATTERN},
      {INT.name(), "", ValidationRule.VALIDATION_RULE_MATCH_PATTERN},
      {EXT.name(), generateRandomString(21), String.format(VR_MAX_LENGTH, 20)},
      {EXT.name(), generateRandomString(19) + " ", ValidationRule.VALIDATION_RULE_MATCH_PATTERN},
      {EXT.name(), "", ValidationRule.VALIDATION_RULE_MATCH_PATTERN},
    };
  }

  @DataProvider
  public static Object[][] getInvalidBPContractNumbers() {
    return new Object[][] {
      {generateRandomString(31), String.format(VR_MAX_LENGTH, 30)},
      {"", String.format(VR_MIN_LENGTH, 1)}
    };
  }

  @DataProvider
  public static Object[][] getInvalidBPContractNumbersSearchClaims() {
    return new Object[][] {
      {generateRandomString(21), String.format(VR_MAX_LENGTH, 20)},
      {"", String.format(VR_MIN_LENGTH, 1)}
    };
  }

  @DataProvider
  public static Object[][] getFirstNameInvalidLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {StringUtils.generateRandomString(66), String.format(VR_MAX_LENGTH, 65)},
    };
  }

  @DataProvider
  public static Object[][] getLastNameInvalidLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {StringUtils.generateRandomString(129), String.format(VR_MAX_LENGTH, 128)},
    };
  }

  @DataProvider
  public static Object[][] getPeriodInMonthsInvalidValues() {
    return new Object[][] {
      {"0", String.format(VR_MINIMUM_SIZE_VALUE, 1)},
      {"-1", String.format(VR_MINIMUM_SIZE_VALUE, 1)},
      {"1201", String.format(VR_MAXIMUM_SIZE_VALUE, 1200)},
    };
  }

  @DataProvider
  public static Iterator<String> getBirthDateFormatMismatchValues() {
    return List.of(
            "",
            "1970 01 01",
            "1970.01.01",
            "abcd-ef-gh",
            "1970/01/01",
            " 1970-01-01",
            "1970-01-01 ")
        .iterator();
  }

  @DataProvider
  public static Iterator<String> getPeriodInMonthsDifferentTypeValues() {
    return List.of("", "abcd", "@?</", "10.12").iterator();
  }

  @DataProvider
  public static Iterator<String> getTenantUnsupportedValues() {
    return List.of(
            "",
            "QQ",
            " " + ListUtils.getRandomObject(ClaimsTenant.values()).name(),
            ListUtils.getRandomObject(ClaimsTenant.values()).name() + " ")
        .iterator();
  }

  @DataProvider
  public Object[][] getInvalidEmailLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(101), String.format(VR_MAX_LENGTH, 100)},
    };
  }

  @DataProvider
  public Object[][] getInvalidPhoneNumberLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(101), String.format(VR_MAX_LENGTH, 100)},
    };
  }

  @DataProvider
  public Object[][] getInvalidCountryCodeLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(3), String.format(VR_MAX_LENGTH, 2)},
    };
  }

  @DataProvider
  public Object[][] getInvalidPostCodeLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(11), String.format(VR_MAX_LENGTH, 10)},
    };
  }

  @DataProvider
  public Object[][] getInvalidCityLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(61), String.format(VR_MAX_LENGTH, 60)},
    };
  }

  @DataProvider
  public Object[][] getInvalidStreetLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(80), String.format(VR_MAX_LENGTH, 79)},
    };
  }

  @DataProvider
  public Object[][] getInvalidStreetNumberLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(11), String.format(VR_MAX_LENGTH, 10)},
    };
  }

  @DataProvider
  public Object[][] getInvalidIbanLength() {
    return new Object[][] {
      {generateRandomString(14), String.format(VR_MIN_LENGTH, 15)},
      {generateRandomString(35), String.format(VR_MAX_LENGTH, 34)},
    };
  }

  @DataProvider
  public Object[][] getInvalidBicLength() {
    return new Object[][] {
      {generateRandomString(7), String.format(VR_MIN_LENGTH, 8)},
      {generateRandomString(12), String.format(VR_MAX_LENGTH, 11)},
    };
  }

  @DataProvider
  public Object[][] getInvalidLocalAccountNumberLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(39), String.format(VR_MAX_LENGTH, 38)},
    };
  }

  @DataProvider
  public Object[][] getInvalidLocalBankCodeLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(12), String.format(VR_MAX_LENGTH, 11)},
    };
  }

  @DataProvider
  public Object[][] getInvalidEventCodeLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(6), String.format(VR_MAX_LENGTH, 5)},
    };
  }

  @DataProvider
  public Object[][] getInvalidPaymentStatusLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(4), String.format(VR_MAX_LENGTH, 3)},
    };
  }

  @DataProvider
  public Object[][] getInvalidBookingTypesLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(3), String.format(VR_MAX_LENGTH, 2)},
    };
  }
}
