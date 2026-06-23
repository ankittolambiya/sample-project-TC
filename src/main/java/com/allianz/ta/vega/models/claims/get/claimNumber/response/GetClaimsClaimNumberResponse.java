package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetClaimsClaimNumberResponse {
  private String azClaimNumber;
  private ClaimStatusWithDate claimStatus;
  private String contractNumber;
  private ClaimType claimType;
  private String subCoverageTypeCode;
  private String claimSettlementType;
  private Event event;
  private String claimCreationDate;
  private String claimClosingDate;
  private String circumstances;
  private AdditionalInsurance additionalInsurance;
  private ClaimedAmount claimedAmount;
  private Trip trip;
  private List<Document> documents;
  private List<InvolvedPerson> involvedPersons;
  private InvolvedPartiesCounts involvedPartiesCounts;
  private Contract contract;
  private AutomationAssessment automationAssessment;
  private String applicationChannel;
  private String recourseInfo;
  private ProductPackage productPackage;
  private AutomationConsent automationConsent;
}
