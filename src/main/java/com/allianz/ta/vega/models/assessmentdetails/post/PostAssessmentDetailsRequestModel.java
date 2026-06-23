package com.allianz.ta.vega.models.assessmentdetails.post;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class PostAssessmentDetailsRequestModel {
  private String status;
  private String feedback;
}
