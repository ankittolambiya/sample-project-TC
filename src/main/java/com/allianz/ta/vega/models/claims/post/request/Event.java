package com.allianz.ta.vega.models.claims.post.request;

import lombok.Getter;

@Getter
public class Event {
  public String eventDate;
  public String eventCode;
  public Location location;
}
