package com.allianz.ta.vega.models.documentrequirements.response;

import java.util.List;
import lombok.Data;

@Data
public class DocumentRequirementsResponse {
  private String documentTemplateId;
  private String type;
  private boolean required;
  private String description;
  private List<String> allowedExtensions;
}
