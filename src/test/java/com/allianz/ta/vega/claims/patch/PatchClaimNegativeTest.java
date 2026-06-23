package com.allianz.ta.vega.claims.patch;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE005;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE029;
import static com.allianz.constants.requestenums.ErrorCode.CE031;
import static com.allianz.constants.requestenums.PatchOperation.ADD;
import static com.allianz.constants.requestenums.PatchOperation.REMOVE;
import static com.allianz.constants.requestenums.PatchOperation.REPLACE;
import static com.allianz.ta.vega.data.GetClaimsData.SMPOP_CLAIM;
import static com.allianz.ta.vega.data.ModClaimsData.getValidPatchOp;
import static com.allianz.ta.vega.data.PostClaimsData.getRequestBodyAllFields;
import static com.allianz.ta.vega.data.constants.ClaimModPatchPath.PRODUCT_PACKAGE_NAME;
import static com.allianz.ta.vega.data.constants.ClaimModPatchPath.RECOURSE_INFO;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_ARRAY_ITEMS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_PACKAGE_KEY_CONTRACT_IS_NOT_SMPOP;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_PACKAGE_KEY_PACKAGE_MUST_BELONG_CLAIM_CLASS;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.ta.vega.data.constants.ModClaimsParameters.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.ModClaimsParameters.OP;
import static com.allianz.ta.vega.data.constants.ModClaimsParameters.PATH;
import static com.allianz.ta.vega.data.constants.ModClaimsParameters.VALUE;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.ta.vega.data.ModClaimsData;
import com.allianz.ta.vega.data.constants.ClaimModPatchPath;
import com.allianz.ta.vega.data.constants.RecourseInfo;
import com.allianz.ta.vega.requests.ClaimsModificationRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.ListUtils;
import io.restassured.http.ContentType;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PatchClaimNegativeTest {
  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final ClaimsModificationRequest api =
      new TravelClaimsApiProvider().getClaimsModificationRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private String azClaimNumber;

  @BeforeClass()
  public void prepareDataInDB() {
    String requestBody = getRequestBodyAllFields(ICS);
    tccSteps.prepareDataInDB(requestBody);
    azClaimNumber = apiClaims.postClaims(requestBody).getClaimNumber();
  }

  @Test(
      description = "Check error response when missing required parameter",
      dataProvider = "getMissingParametersPatchOp",
      dataProviderClass = ModClaimsData.class)
  public void missingRequiredParameterTest(JsonPatchRequestModel model, String parameter) {
    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE003).requiredParameter(parameter));
  }

  @Test(description = "Check error response when empty array provided")
  public void emptyOpArrayTest() {
    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE004)
                .invalidParameter("[]")
                .validationRule(String.format(VR_MIN_ARRAY_ITEMS, 1)));
  }

  @Test(
      description = "Check error response when azClaimNumber has invalid length",
      dataProvider = "getClaimNumbersInvalidLength",
      dataProviderClass = ModClaimsData.class)
  public void azClaimNumberInvalidLengthTest(String azClaimNumber, String rule) {
    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .addPatchOperation(getValidPatchOp())
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE004).invalidParameter(AZ_CLAIM_NUMBER).validationRule(rule));
  }

  @Test(description = "Check error response when patching package and contract is not SMPOP")
  public void contractIsNotSMPOPWhenPatchPackageTest() {
    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .addPatchOperation(new JsonPatchRequestModel(PRODUCT_PACKAGE_NAME.getPath(), ADD, "QQ"))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE005).validationRule(VR_PACKAGE_KEY_CONTRACT_IS_NOT_SMPOP));
  }

  @Test(
      description =
          "Check error response when patching package and package is not belong claim class")
  public void packageIsNotBelongToClaimTest() {
    api.patchBuilder()
        .azClaimNumber(SMPOP_CLAIM)
        .addPatchOperation(new JsonPatchRequestModel(PRODUCT_PACKAGE_NAME.getPath(), ADD, "QQ"))
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE005).validationRule(VR_PACKAGE_KEY_PACKAGE_MUST_BELONG_CLAIM_CLASS));
  }

  @Test(description = "Check error response when path has unsupported value")
  public void unsupportedPathValueTest() {
    JsonPatchRequestModel model = new JsonPatchRequestModel("/incorrectPath", ADD, "");

    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(String.format(PATH, 0))
                .supportedValues(ClaimModPatchPath.getValues().toArray()));
  }

  @Test(description = "Check error response when op has unsupported value")
  public void unsupportedOpValueTest() {
    JsonPatchRequestModel model =
        new JsonPatchRequestModel(
            RECOURSE_INFO.getPath(),
            REMOVE,
            ListUtils.getRandomObject(RecourseInfo.values()).getRecourse());

    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .containsError(
            error(CE014)
                .invalidParameter(String.format(OP, 0))
                .supportedValues(REPLACE.name().toLowerCase(), ADD.name().toLowerCase()));
  }

  @Test(description = "Check error response when azClaimNumber not found")
  public void claimNotFoundTest() {
    api.patchBuilder()
        .azClaimNumber("11111111111")
        .addPatchOperation(getValidPatchOp())
        .performRequest()
        .is404WithErrorScheme()
        .containsError(error(CE019).invalidParameter(AZ_CLAIM_NUMBER));
  }

  @Test(description = "Check error response when recourseInfo value does not match the datalist")
  public void recourseInfoValueNotMatchTest() {
    JsonPatchRequestModel model =
        new JsonPatchRequestModel(RECOURSE_INFO.getPath(), ADD, "Incorrect recourse value");

    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .addPatchOperation(model)
        .performRequest()
        .is400WithErrorScheme()
        .containsErrors(error(CE029).invalidParameter(String.format(VALUE, 0)));
  }

  @Test(description = "Check error response when empty request body provided")
  public void emptyRequestBodyTest() {
    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .body("")
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE002));
  }

  @Test(description = "Check error response when general syntax error provided")
  public void generalSyntaxErrorTest() {
    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .body(",")
        .performRequest()
        .is400WithErrorScheme()
        .containsError(error(CE031));
  }

  @Test(description = "Check error response when invalid content-type header provided")
  public void invalidContentTypeTest() {
    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .contentType(ContentType.TEXT.toString())
        .addPatchOperation(getValidPatchOp())
        .performRequest()
        .is415WithErrorScheme()
        .containsError(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }

  @AfterClass(alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
