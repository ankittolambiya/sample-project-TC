package com.allianz.ta.vega.models.abs;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ClaimExtEntity {
  public AbsPaymentTransactions[] paymentTransactions;
  public String claimSettlementType;
  public ProductPackage productPackage;
  private List<AssessmentDetails> assessmentDetails;
}
