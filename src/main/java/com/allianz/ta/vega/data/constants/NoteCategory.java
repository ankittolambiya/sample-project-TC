package com.allianz.ta.vega.data.constants;

public enum NoteCategory {
  DOCUMENT_LETTER_TEXT("document_letter_text"),
  INFORMATIONAL_COMMENT("informational_comment"),
  SETTLEMENT_COMMENT("settlement_comment");

  NoteCategory(String value) {
    this.value = value;
  }

  private String value;

  @Override
  public String toString() {
    return this.value;
  }
}
