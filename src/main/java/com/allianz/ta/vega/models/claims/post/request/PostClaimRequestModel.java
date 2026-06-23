package com.allianz.ta.vega.models.claims.post.request;

import java.util.List;
import lombok.Data;

@Data
public class PostClaimRequestModel {
  public AdditionalInsurance additionalInsurance;
  public String contractNumber;
  public String contractNumberType;
  public String bpContractNumber;
  public String productPackageId;
  public String countryOfResidence;
  public String claimTypeCode;
  public String subCoverageTypeCode;
  public String circumstances;
  public String applicationChannel;
  public Event event;
  public List<InvolvedPersonRequest> involvedPersons;
  public TripRequest trip;
  public Form form;
  public List<String> draftDocumentIds;
  public AutomationConsent automationConsent;
}
