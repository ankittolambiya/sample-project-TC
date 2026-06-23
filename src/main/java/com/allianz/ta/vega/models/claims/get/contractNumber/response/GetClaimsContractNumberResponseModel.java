package com.allianz.ta.vega.models.claims.get.contractNumber.response;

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
public class GetClaimsContractNumberResponseModel {
  public String azClaimNumber;
  public String contractNumber;
  public ClaimType claimType;
  public ClaimStatus claimStatus;
  public Event event;
  public String claimCreationDate;
  @EqualsAndHashCode.Exclude public String claimClosingDate;
}
