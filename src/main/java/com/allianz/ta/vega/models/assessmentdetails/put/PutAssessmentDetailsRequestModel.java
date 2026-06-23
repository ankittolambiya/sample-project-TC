package com.allianz.ta.vega.models.assessmentdetails.put;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class PutAssessmentDetailsRequestModel {
  private String status;
  private String feedback;
}
