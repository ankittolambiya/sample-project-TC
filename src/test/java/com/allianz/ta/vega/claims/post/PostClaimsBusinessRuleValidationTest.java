package com.allianz.ta.vega.claims.post;

import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.ta.vega.data.PostClaimsData.getRequestBodyAllFields;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_OP_BR_CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_PRODUCT_PACKAGE_ID_MUST_BE_PROVIDED;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.ta.vega.data.constants.ContractCategory.OP;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.APPLICATION_CHANNEL;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.PRODUCT_PACKAGE_ID;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.JsonUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PostClaimsBusinessRuleValidationTest {

  private final TravelClaimsClaimsRequest api = new TravelClaimsApiProvider().getClaimsRequest();
  TCCSteps tccSteps;

  @BeforeMethod
  public void init() {
    tccSteps = new TCCSteps();
  }

  @Test(
      description =
          "POST claims for Open Policy contract when productPackageId not provided (BusinessRules)",
      dataProvider = "getApplicationChannelsForOpenPolicyValidation",
      dataProviderClass = PostClaimsData.class)
  public void claimsFailedOpenPolicyWithoutProductPackageId(String applicationChannel) {
    String requestBody = getRequestBodyAllFields(OP);
    requestBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, APPLICATION_CHANNEL, applicationChannel);
    requestBody = JsonUtils.removeFieldByJsonPath(requestBody, PRODUCT_PACKAGE_ID);
    tccSteps.prepareDataInDB(requestBody);

    api.postClaims(requestBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE005)
                .invalidParameter(PRODUCT_PACKAGE_ID)
                .validationRule(VR_PRODUCT_PACKAGE_ID_MUST_BE_PROVIDED));
  }

  @Test(description = "POST claims when bpContractNumber specified for ICS contract category")
  public void cannotSendBpContractNumberWithNonOpenPolicyTest() {
    String requestBody = getRequestBodyAllFields(ICS);
    requestBody = JsonUtils.addFieldJsonPath(requestBody, "$.bpContractNumber", "TESTCONTRACT123");
    tccSteps.prepareDataInDB(requestBody);

    api.postClaims(requestBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE005).validationRule(VR_OP_BR_CONTRACT_NUMBER));
  }

  @AfterMethod(alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
