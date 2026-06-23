package com.allianz.ta.vega.data.constants;

import com.allianz.ta.vega.models.claims.post.response.ClaimStatus;

public class DefaultClaimStatuses {

  public static final ClaimStatus COMPLETE_WITHOUT_DOCUMENTS =
      new ClaimStatus("WD", "Completed without documents");
  public static final ClaimStatus SUBMITTED = new ClaimStatus("SU", "Submitted");
}
