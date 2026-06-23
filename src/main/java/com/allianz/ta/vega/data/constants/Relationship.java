package com.allianz.ta.vega.data.constants;

public enum Relationship {
  BUSINESS_PARTNER("BusinessPartner"),
  COMPANION("Companion"),
  GRANDPARENT("Grandparent"),
  SPOUSE("Spouse"),
  CHILD("Child"),
  TRAVEL_COMPANION("TravelCompanion"),
  RELATIVE("Relative"),
  PARENT("Parent"),
  OTHER("Other");

  private String value;

  Relationship(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return this.value;
  }
}
