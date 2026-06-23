package com.allianz.ta.vega.models.abs;

import groovy.transform.EqualsAndHashCode;
import groovy.transform.ToString;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;

@EqualsAndHashCode
@ToString
@With
@AllArgsConstructor
@NoArgsConstructor
public class LossEventDescription {
  public String description;
  public String descriptionDateTime;
}
