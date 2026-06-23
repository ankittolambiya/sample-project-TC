package com.allianz.ta.vega.data.constants;

import static com.allianz.constants.requestenums.PatchOperation.ADD;
import static com.allianz.constants.requestenums.PatchOperation.REPLACE;

import com.allianz.constants.requestenums.PatchOperation;
import com.google.gson.annotations.SerializedName;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ClaimModPatchPath {
  @SerializedName("/recourseInfo")
  RECOURSE_INFO("/recourseInfo", List.of(ADD, REPLACE)),

  @SerializedName("/productPackage/name")
  PRODUCT_PACKAGE_NAME("/productPackage/name", List.of(ADD, REPLACE));

  private final String path;
  private final List<PatchOperation> availableOperations;

  @Override
  public String toString() {
    return this.path;
  }

  public static List<String> getValues() {
    return Arrays.stream(values()).map(ClaimModPatchPath::getPath).collect(Collectors.toList());
  }
}
