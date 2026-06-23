package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import com.allianz.ta.vega.models.claims.post.response.ClaimStatus;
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
public class ClaimStatusWithDate {
  public String updateDate;
  public String description;
  public String claimStatusCode;

  public ClaimStatusWithDate(ClaimStatus claimStatus) {
    this.updateDate = null;
    this.description = claimStatus.description;
    this.claimStatusCode = claimStatus.claimStatusCode;
  }
}
