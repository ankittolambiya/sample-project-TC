package com.allianz.ta.vega.models.draftdoc.uploadlink;

import com.allianz.ta.vega.models.document.uploadlink.Document;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DraftDocUploadLinkRequestModel {
  private Document draftDocument;
}
