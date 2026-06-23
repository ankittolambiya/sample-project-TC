package com.allianz.ta.vega.data;

import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.AUTOMATIC_PAYMENT;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.BENEFIT_CODE;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.CATEGORY;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.CLAIMED_AMOUNT;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.COMMENT;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.COST_AMOUNT;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.COST_TEXT;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.CURRENCY;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.DEDUCTIBLE_AMOUNT;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.DEDUCTIBLE_TEXT;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.FINAL_AMOUNT;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.ID;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.INVOICE;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.ISSUING_DATE_TIME;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.PAYMENT_DATA;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.RECEIPT_DATE_TIME;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.SUB_COVERAGE_SEQUENCE_NUMBER;
import static com.allianz.utils.DataUtils.buildEnvPath;
import static com.allianz.utils.ListUtils.getRandomObject;
import static com.allianz.utils.StringUtils.generateRandomStringOnlyDigits;

import com.allianz.utils.JsonUtils;
import java.util.Iterator;
import java.util.List;
import org.testng.annotations.DataProvider;

public class PostPaymentData {

  private static final String POST_PAYMENT_ALL_FIELDS_REQUEST =
      buildEnvPath("src/main/resources/data/payment/PaymentAllFields.json");
  private static final String POST_PAYMENT_ONLY_REQUIRED_FIELDS_REQUEST =
      buildEnvPath("src/main/resources/data/payment/PaymentOnlyRequiredFields.json");
  public static final List<String> CURRENCY_SUPPORTED_VALUES =
      List.of("EUR", "USD", "GBP", "PLN", "BYN");
  public static final String CATEGORY_SUPPORTED_VALUES = "D1";
  public static final String UNSUPPORTED_CATEGORY = "A1";
  public static final String UNSUPPORTED_CURRENCY = "XXX";

  public static String getPostPaymentAllFields() {
    return JsonUtils.extractFromFile(POST_PAYMENT_ALL_FIELDS_REQUEST);
  }

  public static String getPostPaymentOnlyRequiredFields() {
    return JsonUtils.extractFromFile(POST_PAYMENT_ONLY_REQUIRED_FIELDS_REQUEST);
  }

  @DataProvider
  public Object[][] getRequiredFields() {
    return new Object[][] {
      {AUTOMATIC_PAYMENT},
      {INVOICE},
      {SUB_COVERAGE_SEQUENCE_NUMBER},
      {BENEFIT_CODE},
      {RECEIPT_DATE_TIME},
      {ISSUING_DATE_TIME},
      {PAYMENT_DATA},
      {ID},
      {FINAL_AMOUNT},
      {CURRENCY},
      {String.format(DEDUCTIBLE_TEXT, 0)},
      {String.format(DEDUCTIBLE_AMOUNT, 0)},
      {String.format(COST_TEXT, 0)},
      {String.format(COST_AMOUNT, 0)},
      {String.format(CATEGORY, 0)},
      {String.format(COMMENT, 0)}
    };
  }

  @DataProvider
  public Object[][] getInvalidAzClaimNumber() {
    return new Object[][] {
      {generateRandomStringOnlyDigits(10), String.format(VR_MIN_LENGTH, 11)},
      {generateRandomStringOnlyDigits(13), String.format(VR_MAX_LENGTH, 12)},
    };
  }

  @DataProvider
  public Object[][] getInvalidMinLengthFields() {
    return new Object[][] {
      {SUB_COVERAGE_SEQUENCE_NUMBER},
      {BENEFIT_CODE},
      {ID},
      {String.format(DEDUCTIBLE_TEXT, 0)},
      {String.format(COST_TEXT, 0)},
      {String.format(COMMENT, 0)}
    };
  }

  @DataProvider
  public Object[][] getDateTimeFields() {
    return new Object[][] {{RECEIPT_DATE_TIME}, {ISSUING_DATE_TIME}};
  }

  @DataProvider
  public Object[][] getAmountFieldsMinValue() {
    return new Object[][] {{CLAIMED_AMOUNT}, {FINAL_AMOUNT}, {String.format(COST_AMOUNT, 0)}};
  }

  @DataProvider
  public Object[][] getAmountFieldsMultipleOfFactor() {
    return new Object[][] {
      {CLAIMED_AMOUNT, 0.00001},
      {FINAL_AMOUNT, 10.1234},
      {String.format(DEDUCTIBLE_AMOUNT, 0), 123.456},
      {String.format(COST_AMOUNT, 0), 123.456}
    };
  }

  public static String getRandomCurrency() {
    return getRandomObject(CURRENCY_SUPPORTED_VALUES);
  }

  @DataProvider
  public Object[][] getNonBooleanValues() {
    return new Object[][] {{"String"}, {'b'}, {123}, {123.12}};
  }

  @DataProvider
  public Iterator<String> getMoneyTextLabelParameters() {
    return List.of(String.format(DEDUCTIBLE_TEXT, 0), String.format(COST_TEXT, 0)).iterator();
  }
}
