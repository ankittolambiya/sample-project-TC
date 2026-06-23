package com.allianz.ta.vega.models.notes.get;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@EqualsAndHashCode
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class GetNotesResponse {
  private String noteCreationDateTime;
  private Category category;
  private String comment;
}
