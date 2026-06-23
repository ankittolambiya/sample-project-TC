package com.allianz.ta.vega.data;

import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.PostDocumentTypeParameters.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.PostDocumentTypeParameters.DOCUMENT_ID;
import static com.allianz.utils.DataUtils.buildEnvPath;
import static com.allianz.utils.StringUtils.generateRandomStringOnlyDigits;

import com.allianz.ta.vega.data.constants.DocumentType;
import com.allianz.utils.JsonUtils;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;
import org.testng.annotations.DataProvider;

public class PostDocumentTypeData {
  private static final String DOCUMENT_TYPE_REQUEST_BODY =
      buildEnvPath("src/main/resources/data/documenttype/DocumentTypeRequestBody.json");
  public static final String AZ_CLAIM_NUMBER_EMPTY_DOCUMENTS = "20254012894";
  public static final String AZ_CLAIM_NUMBER_WITH_DOCUMENT = "20254013736";
  public static final Map<String, String> AZ_CLAIM_NUMBER_WITH_OUTGOING_DOCUMENT =
      Map.of(
          AZ_CLAIM_NUMBER,
          "20234066021",
          DOCUMENT_ID,
          "V283767166949E50532D6837FDDE99A062234546417AE8EEB8EAB4D512A9D9E6571E562488A048B803D6861E8A330F2186");

  public static String getDocumentTypeRequestBody() {
    return JsonUtils.extractFromFile(DOCUMENT_TYPE_REQUEST_BODY);
  }

  @DataProvider
  public static Iterator<String> getDocumentTypes() {
    return Arrays.stream(DocumentType.values()).map(DocumentType::name).iterator();
  }

  @DataProvider
  public Object[][] getInvalidAzClaimNumberLength() {
    return new Object[][] {
      {generateRandomStringOnlyDigits(10), String.format(VR_MIN_LENGTH, 11)},
      {generateRandomStringOnlyDigits(13), String.format(VR_MAX_LENGTH, 12)}
    };
  }
}
