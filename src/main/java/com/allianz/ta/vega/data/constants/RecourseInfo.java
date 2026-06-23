package com.allianz.ta.vega.data.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RecourseInfo {
  CHECK_POSSIBILITY("Check possibility"),
  POTENTIAL_RECOURSE("Potential Recourse"),
  NO_RECOURSE("No recourse"),
  RECOURSE("Recourse");

  private final String recourse;
}
