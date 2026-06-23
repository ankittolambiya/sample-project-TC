package com.allianz.ta.vega.utils.converters;

import com.allianz.ta.vega.models.abs.ClaimInfo;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;

public class ClaimStatusMapper {

  public static final Status DEFAULT_STATUS = new Status("UN", "Undefined");
  public static final String STATUS_FOR_KEPT_OPEN_REASON = "PF";

  private static final Map<String, Status> businessProcessStatusMap =
      ImmutableMap.<String, Status>builder()
          .put("NE", new Status("SU", "Submitted"))
          .put("PA", new Status("PA", "Pending assignment"))
          .put("UI", new Status("UI", "Under investigation"))
          .put("DE", new Status("DE", "Denied"))
          .put("PD", new Status("PD", "Paid"))
          .put("FN", new Status("WD", "Completed without documents"))
          .build();

  private static final Map<String, Status> keptOpenReasonMap =
      ImmutableMap.<String, Status>builder()
          .put("PR", new Status("IP", "In progress"))
          .put("DN", new Status("DR", "Additional documents required"))
          .put("WP", new Status("RP", "Ready to be paid"))
          .build();

  public static Status mapClaimStatus(ClaimInfo claimInfo) {
    if (STATUS_FOR_KEPT_OPEN_REASON.equals(claimInfo.businessProcessStatus)) {
      return keptOpenReasonMap.getOrDefault(claimInfo.keptOpenReason, DEFAULT_STATUS);
    } else {
      return businessProcessStatusMap.getOrDefault(claimInfo.businessProcessStatus, DEFAULT_STATUS);
    }
  }

  @Data
  @AllArgsConstructor
  public static final class Status {
    public String code;
    public String description;
  }
}
