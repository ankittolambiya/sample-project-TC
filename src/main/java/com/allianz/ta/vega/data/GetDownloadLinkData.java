package com.allianz.ta.vega.data;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;

import com.allianz.utils.StringUtils;
import org.testng.annotations.DataProvider;

public class GetDownloadLinkData {

  public static final String NON_EXISTENT_VALID_CLAIM_NUMBER = "30225051171";

  @DataProvider
  public static Object[][] getInvalidAzClaimNumber() {
    return new Object[][] {
      {StringUtils.generateRandomString(10), String.format(VALIDATION_RULE_MIN_LENGTH, 11)},
      {StringUtils.generateRandomString(13), String.format(VR_MAX_LENGTH, 12)}
    };
  }

  public static class RequestParameters {
    public static final String AZ_CLAIM_NUMBER = "azClaimNumber";
    public static final String DOCUMENT_ID = "documentId";
  }
}
