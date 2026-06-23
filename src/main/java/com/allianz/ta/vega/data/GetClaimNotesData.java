package com.allianz.ta.vega.data;

import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.utils.StringUtils.generateRandomString;

import org.testng.annotations.DataProvider;

public class GetClaimNotesData {

  public static final String CLAIM_NUMBER_HAVING_NOTES = "20253952614";
  public static final String CLAIM_NUMBER_WITHOUT_NOTES = "20254099853";
  public static final String NON_EXISTENT_VALID_CLAIM_NUMBER = "30225051171";

  @DataProvider
  public static Object[][] getInvalidAzClaimNumber() {
    return new Object[][] {
      {generateRandomString(10), String.format(VR_MIN_LENGTH, 11)},
      {generateRandomString(13), String.format(VR_MAX_LENGTH, 12)}
    };
  }
}
