package com.allianz.ta.vega.models.claims.search.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.With;

@EqualsAndHashCode
@ToString
@With
@NoArgsConstructor
@AllArgsConstructor
public class SearchClaimsResponseModel {
  public String azClaimNumber;
  public String contractNumber;
  public ClaimType claimType;
  public ClaimStatus claimStatus;
  public List<PaymentTransactions> paymentTransactions;
  public Event event;
  public String claimCreationDate;
  @EqualsAndHashCode.Exclude public String claimClosingDate;
}
