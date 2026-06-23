package com.allianz.ta.vega.models.claims.get.contractNumber.response;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode
@ToString
@AllArgsConstructor
public class ClaimStatus {

  public String claimStatusCode;
  public String description;
  public String updateDate;
}
