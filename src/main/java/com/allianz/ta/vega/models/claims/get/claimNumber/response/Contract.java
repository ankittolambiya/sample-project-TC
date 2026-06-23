package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import java.util.List;
import lombok.Data;

@Data
public class Contract {
  private String extContractNumber;
  private String intContractNumber;
  private String masterContractNumber;
  private List<RefContract> referencedContracts;
}
