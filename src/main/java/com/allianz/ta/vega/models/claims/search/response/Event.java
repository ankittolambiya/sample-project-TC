package com.allianz.ta.vega.models.claims.search.response;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode
@ToString
@AllArgsConstructor
public class Event {
  public String eventCode;
  public String eventDate;
}
