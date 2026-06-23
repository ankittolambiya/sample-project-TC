package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode
@ToString
public class DamagedProperty {
  public String address;
  public Boolean presenceRequired;
  public Boolean mainResidence;
}
