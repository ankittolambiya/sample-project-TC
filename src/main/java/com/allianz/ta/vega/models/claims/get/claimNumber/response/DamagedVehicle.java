package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode
@ToString
public class DamagedVehicle {
  public DamageCost damageCost;
  public VehicleRent vehicleRent;
}
