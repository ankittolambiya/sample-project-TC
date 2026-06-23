package com.allianz.ta.vega.models.abs;

import java.util.List;
import lombok.Data;

@Data
public class Claim {
  private String classId;
  private List<LossEventDescriptionListItem> lossEventDescriptionList;
  private String self;
  private String claimProcessState;
  private String creationDateTime;
  private ClaimExtEntity extEntity;
  private String claimNumber;
  private String lossDateTime;
  private String lossType;
  private List<LossEventDescription> lossEventDescriptions;
  private List<Person> parties;
  private String recourseInfo;
  private String masterContractNumber;
  private List<AssistanceCases> assistanceCases;
  private Contract contract;
}
