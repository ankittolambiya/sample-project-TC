package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode
@ToString
public class MedicalConsent {
  public boolean provided;
  public String validFrom;
}
