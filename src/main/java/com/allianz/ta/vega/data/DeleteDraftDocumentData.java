package com.allianz.ta.vega.data;

import java.util.Iterator;
import java.util.List;
import org.testng.annotations.DataProvider;

public class DeleteDraftDocumentData {
  @DataProvider
  public static Iterator<String> getInvalidDraftDocumentIds() {
    return List.of("   123   ", "#!&@^_$*", "itsNotADigit").iterator();
  }
}
