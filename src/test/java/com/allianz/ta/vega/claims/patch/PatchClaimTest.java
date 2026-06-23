package com.allianz.ta.vega.claims.patch;

import static com.allianz.ta.vega.data.GetClaimsData.SMPOP_CLAIM;
import static com.allianz.ta.vega.data.ModClaimsData.getPatchProductPackageOp;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;

import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.ta.vega.data.ModClaimsData;
import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.requests.ClaimsModificationRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.JsonUtils;
import java.util.List;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PatchClaimTest {

  private final TravelClaimsClaimsRequest apiClaims =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final ClaimsModificationRequest api =
      new TravelClaimsApiProvider().getClaimsModificationRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private String azClaimNumber;

  @BeforeMethod()
  public void prepareDataInDB() {
    String requestBody = PostClaimsData.getRequestBodyOnlyRequiredFields(ICS);
    tccSteps.prepareDataInDB(requestBody);
    azClaimNumber = apiClaims.postClaims(requestBody).getClaimNumber();
  }

  @Test(
      description = "Apply every patch ops when changing parameter not exist on a person",
      dataProvider = "getEveryPatchOp",
      dataProviderClass = ModClaimsData.class)
  public void applyPatchOpWhenParameterNotExistTest(JsonPatchRequestModel model) {
    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody()
        .checkChangesApplied(azClaimNumber, model);
  }

  @Test(
      description = "Apply every patch ops when changing parameter already exist on a person",
      dataProvider = "getEveryPatchOp",
      dataProviderClass = ModClaimsData.class)
  public void applyPatchOpWhenParameterAlreadyExistTest(JsonPatchRequestModel model) {
    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .body(JsonUtils.serialize(ModClaimsData.getAddPathOp()))
        .performRequest()
        .is204NoBody();

    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody()
        .checkChangesApplied(azClaimNumber, model);
  }

  @Test(
      description =
          "Apply more then one ops in the one request - the latest op is overwriting the rest")
  public void moreThenOnePatchOpInOneRequestTest() {
    List<JsonPatchRequestModel> ops = ModClaimsData.getMultipleValidPatchOps();

    api.patchBuilder()
        .azClaimNumber(azClaimNumber)
        .body(JsonUtils.serialize(ops))
        .performRequest()
        .is204NoBody()
        .checkChangesApplied(azClaimNumber, ops.get(ops.size() - 1));
  }

  @Test(description = "Apply changing product package name on SMPOP claim")
  public void changeProductPackageNameSMPOPTest() {
    JsonPatchRequestModel model = getPatchProductPackageOp();

    api.patchBuilder()
        .azClaimNumber(SMPOP_CLAIM)
        .addPatchOperation(model)
        .performRequest()
        .is204NoBody()
        .checkChangesApplied(SMPOP_CLAIM, model);
  }

  @AfterClass(alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
