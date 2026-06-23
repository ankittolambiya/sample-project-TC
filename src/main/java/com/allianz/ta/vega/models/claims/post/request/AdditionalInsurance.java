package com.allianz.ta.vega.models.claims.post.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdditionalInsurance {
  public String description;
  public String existent;
}
