package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@EqualsAndHashCode
@ToString
@Getter
public class Location {
  public String city;
  public String countryCode;
}
