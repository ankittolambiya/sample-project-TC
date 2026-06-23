package com.allianz.ta.vega.models.abs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentDetails {
  private String classId;
  private String externalSystemFeedback;
  private String externalSystemStatus;
  private String self;
}
