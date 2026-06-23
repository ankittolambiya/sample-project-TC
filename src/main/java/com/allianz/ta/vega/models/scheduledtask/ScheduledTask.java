package com.allianz.ta.vega.models.scheduledtask;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;

@Data
@With
@AllArgsConstructor
public class ScheduledTask {
  private String type;
  private String comment;
}
