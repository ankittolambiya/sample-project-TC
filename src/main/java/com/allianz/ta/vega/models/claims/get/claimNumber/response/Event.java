package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@EqualsAndHashCode
@ToString
@Getter
public class Event {
  public String eventCode;
  public DamagedProperty damagedProperty;
  public DamagedVehicle damagedVehicle;
  public String eventDate;
  public String description;
  public Location location;
}
