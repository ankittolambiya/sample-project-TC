package com.allianz.ta.vega.models.draftdoc.transition;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DraftDocTransitionRequestModel {
  private String azClaimNumber;
  private List<String> draftDocumentIds;
}
