package com.allianz.ta.vega.models.claims.post.request;

import com.allianz.ta.vega.models.claims.get.claimNumber.response.AdditionalInsurance;
import com.allianz.ta.vega.models.claims.get.claimNumber.response.AutomationAssessment;
import lombok.Data;

@Data
public class Form {
  public AutomationAssessment automationAssessment;
  public AdditionalInsurance additionalInsurance;
  public ClaimedAmount claimedAmount;
  public TripForm trip;
}
