package com.allianz.ta.vega.data;

import static com.allianz.ta.vega.data.constants.DraftDocTransitionParameters.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.DraftDocTransitionParameters.DRAFT_DOCUMENT_IDS;

import com.allianz.ta.vega.models.draftdoc.transition.DraftDocTransitionRequestModel;
import com.allianz.utils.JsonUtils;
import java.util.Iterator;
import java.util.List;
import org.testng.annotations.DataProvider;

public class DraftDocTransitionData {

  public static String getRequestModel(String azClaimNumber, String... draftDocIds) {
    return JsonUtils.serialize(
        new DraftDocTransitionRequestModel(azClaimNumber, List.of(draftDocIds)));
  }

  @DataProvider
  public Iterator<String> getRequiredParameters() {
    return List.of(AZ_CLAIM_NUMBER, DRAFT_DOCUMENT_IDS).iterator();
  }
}
