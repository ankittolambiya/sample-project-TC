package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode
@ToString
public class Diagnosis {
  public String name;
  public String conditionStartDate;
  public String firstDateOfDiagnosis;
  public Hospitalisation hospitalisation;
  public String stabilizedCondition;
  public String stabilizedConditionDate;
  public MedicalConsent medicalConsent;
}
