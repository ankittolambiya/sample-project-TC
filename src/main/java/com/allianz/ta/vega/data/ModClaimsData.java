package com.allianz.ta.vega.data;

import static com.allianz.constants.requestenums.PatchOperation.ADD;
import static com.allianz.constants.requestenums.PatchOperation.REPLACE;
import static com.allianz.ta.vega.data.constants.ClaimModPatchPath.PRODUCT_PACKAGE_NAME;
import static com.allianz.ta.vega.data.constants.ClaimModPatchPath.RECOURSE_INFO;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ModClaimsParameters.OP;
import static com.allianz.ta.vega.data.constants.ModClaimsParameters.PATH;
import static com.allianz.ta.vega.data.constants.ModClaimsParameters.VALUE;
import static com.allianz.utils.StringUtils.generateRandomString;

import com.allianz.constants.requestenums.PatchOperation;
import com.allianz.model.jsonpatch.JsonPatchRequestModel;
import com.allianz.ta.vega.data.constants.ClaimModPatchPath;
import com.allianz.ta.vega.data.constants.RecourseInfo;
import com.allianz.utils.ListUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.RandomUtils;
import org.testng.annotations.DataProvider;

public class ModClaimsData {

  private static final Map<ClaimModPatchPath, String> AVAILABLE_PATHS =
      Map.of(RECOURSE_INFO, ListUtils.getRandomObject(RecourseInfo.values()).getRecourse());

  private ModClaimsData() {}

  public static List<ClaimModPatchPath> getAvailablePath() {
    return new ArrayList<>(AVAILABLE_PATHS.keySet());
  }

  @DataProvider
  public static Iterator<JsonPatchRequestModel> getEveryPatchOp() {
    return List.of(
            new JsonPatchRequestModel(
                RECOURSE_INFO.getPath(),
                ADD,
                ListUtils.getRandomObject(RecourseInfo.values()).getRecourse()),
            new JsonPatchRequestModel(
                RECOURSE_INFO.getPath(),
                REPLACE,
                ListUtils.getRandomObject(RecourseInfo.values()).getRecourse()))
        .iterator();
  }

  public static List<JsonPatchRequestModel> getAddPathOp() {
    return List.of(
        new JsonPatchRequestModel(
            RECOURSE_INFO.getPath(),
            ADD,
            ListUtils.getRandomObject(RecourseInfo.values()).getRecourse()));
  }

  public static JsonPatchRequestModel getPatchProductPackageOp() {
    return new JsonPatchRequestModel(
        PRODUCT_PACKAGE_NAME.getPath(),
        ListUtils.getRandomObject(PRODUCT_PACKAGE_NAME.getAvailableOperations()),
        "gold");
  }

  @DataProvider
  public static Object[][] getMissingParametersPatchOp() {
    return new Object[][] {
      {
        new JsonPatchRequestModel(null, REPLACE, AVAILABLE_PATHS.get(RECOURSE_INFO)),
        String.format(PATH, 0)
      },
      {
        new JsonPatchRequestModel(
            RECOURSE_INFO.getPath(), null, AVAILABLE_PATHS.get(RECOURSE_INFO)),
        String.format(OP, 0)
      },
      {new JsonPatchRequestModel(RECOURSE_INFO.getPath(), REPLACE, null), String.format(VALUE, 0)}
    };
  }

  @DataProvider
  public static Object[][] getClaimNumbersInvalidLength() {
    return new Object[][] {
      {generateRandomString(10), String.format(VR_MIN_LENGTH, 11)},
      {generateRandomString(13), String.format(VR_MAX_LENGTH, 12)},
    };
  }

  public static JsonPatchRequestModel getValidPatchOp() {
    ClaimModPatchPath path = ListUtils.getRandomObject(getAvailablePath());
    PatchOperation op = ListUtils.getRandomObject(path.getAvailableOperations());
    Object value = ListUtils.getRandomObject(RecourseInfo.values()).getRecourse();

    return new JsonPatchRequestModel(path.getPath(), op, value);
  }

  public static List<JsonPatchRequestModel> getMultipleValidPatchOps() {
    List<JsonPatchRequestModel> ops = new ArrayList<>();
    for (int i = 0; i < RandomUtils.nextInt(2, 5); i++) {
      ops.add(getValidPatchOp());
    }

    return ops;
  }
}
