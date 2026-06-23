package com.allianz.ta.vega.models.notes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;

@Data
@With
@AllArgsConstructor
public class Note {
  private String category;
  private String comment;
}
