package com.allianz.ta.vega.models.claims.post.response;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode
@ToString
public class PostClaimsResponseModel {

  public String azClaimNumber;
  public ClaimStatus claimStatus;
}
