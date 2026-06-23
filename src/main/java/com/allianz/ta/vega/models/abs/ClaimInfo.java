package com.allianz.ta.vega.models.abs;

import lombok.Getter;

@Getter
public class ClaimInfo {

  public String claimType;
  public String classId;
  public String closingDateTime;
  public String lossDateTime;
  public String businessProcessStatus;
  public ExtEntity extEntity;
  public Claim claim;
  public String contractNumber;
  public String classProduct;
  public String claimClassName;
  public String claimNumber;
  public String keptOpenReason;
  public String notificationDate;
  public String lossType;
}
