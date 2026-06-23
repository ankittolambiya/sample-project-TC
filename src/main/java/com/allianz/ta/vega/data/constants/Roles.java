package com.allianz.ta.vega.data.constants;

import java.util.Arrays;

public enum Roles {
  PH("VN"),
  IP("VP"),
  IN("MVP"),
  IJ("VER"),
  BN("ZLG"),
  FP("AVN"),
  AG("MAK"),
  BP("BPC");

  private final String absValue;

  Roles(String absValue) {
    this.absValue = absValue;
  }

  public static Roles fromAbsValue(String absValue) {
    return Arrays.stream(values())
        .filter(r -> r.absValue.equals(absValue))
        .findFirst()
        .orElse(null);
  }
}
