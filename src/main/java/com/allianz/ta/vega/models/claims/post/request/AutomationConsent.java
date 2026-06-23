package com.allianz.ta.vega.models.claims.post.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutomationConsent {
  public boolean provided;
  public String consentDate;
}
