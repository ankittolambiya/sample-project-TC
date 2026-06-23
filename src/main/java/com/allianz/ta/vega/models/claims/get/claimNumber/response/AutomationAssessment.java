package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutomationAssessment {
  private String status;
  private String feedback;
  private String assessmentDetailId;
}
