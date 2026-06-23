package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvolvedPerson {
  public String personId;
  public String customerNumber;
  public String firstName;
  public String maidenName;
  public String lastName;
  public String birthDate;
  public String genderIdentity;
  public List<String> roles;
  public String relationship;
  public List<Object> diagnoses;
}
