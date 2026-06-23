package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@EqualsAndHashCode
@ToString
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AdditionalInsurance {
  public String description;
  public String existent;
}
