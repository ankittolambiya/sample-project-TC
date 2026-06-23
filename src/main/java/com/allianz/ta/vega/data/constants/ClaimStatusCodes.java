package com.allianz.ta.vega.data.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ClaimStatusCodes {
  SU("Submitted"),
  IP("In progress"),
  DR("Additional documents required"),
  RP("Ready to be paid"),
  PA("Pending assignment"),
  UI("Under investigation"),
  DE("Denied"),
  PD("Paid"),
  WD("Completed without documents");

  private final String description;
}
