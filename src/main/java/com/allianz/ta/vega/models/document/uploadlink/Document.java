package com.allianz.ta.vega.models.document.uploadlink;

import lombok.Builder;
import lombok.Data;
import lombok.With;

@Data
@With
@Builder
public class Document {
  private String templateId;
  private String name;
  private String extension;
  private int sizeInBytes;
  private String description;
}
