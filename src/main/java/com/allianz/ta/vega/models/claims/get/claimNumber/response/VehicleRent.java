package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode
@ToString
public class VehicleRent {
  public String pickUpDate;
  public String returnDate;
  public Liability liability;
}
