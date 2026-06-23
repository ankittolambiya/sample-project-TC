package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode
@ToString
public class Hospitalisation {
  public boolean required;
  public String startDate;
  public boolean ongoing;
  public String endDate;
}
