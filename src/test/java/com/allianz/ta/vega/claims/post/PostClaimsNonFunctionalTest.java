package com.allianz.ta.vega.claims.post;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import org.testng.annotations.Test;

public class PostClaimsNonFunctionalTest {

  private final TravelClaimsClaimsRequest api = new TravelClaimsApiProvider().getClaimsRequest();
  private final ContractCategory contractCategory = ICS;

  @Test(description = "POST claims with unsupported content type")
  public void claimsWithUnsupportedContentType() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);

    api.postClaimsUnsupportedContentType(requestBody)
        .is415WithErrorScheme()
        .containsError(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }
}
