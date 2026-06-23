package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode
@ToString
public class Document {
  private String documentType;
  private String documentLabel;
  private String documentId;
  private String documentName;
  private String uploadDateTime;
}
