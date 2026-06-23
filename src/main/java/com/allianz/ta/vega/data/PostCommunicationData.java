package com.allianz.ta.vega.data;

import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.utils.StringUtils.generateRandomString;

import java.util.Iterator;
import java.util.List;
import org.testng.annotations.DataProvider;

public class PostCommunicationData {

  public static final String CLAIM_TEMPLATE_BLOCKED_BY_BU = "20254106940";
  public static final String UK_CLAIM_NUMBER = "202504147465";

  @DataProvider
  public static Object[][] getInvalidAzClaimNumber() {
    return new Object[][] {
      {generateRandomString(10), String.format(VR_MIN_LENGTH, 11)},
      {generateRandomString(13), String.format(VR_MAX_LENGTH, 12)}
    };
  }

  @DataProvider
  public static Object[][] getRecipientIdInvalidLength() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(255), String.format(VR_MAX_LENGTH, 254)}
    };
  }

  @DataProvider
  public static Iterator<String> getInvalidRecipientId() {
    return List.of("QQ", " ").iterator();
  }
}
