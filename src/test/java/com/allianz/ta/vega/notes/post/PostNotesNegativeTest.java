package com.allianz.ta.vega.notes.post;

import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE014;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.ta.vega.data.PostNotesData.generateNote;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_ARRAY_ITEMS;
import static com.allianz.ta.vega.data.constants.NotesRequestParameters.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.NotesRequestParameters.CATEGORY;
import static com.allianz.ta.vega.data.constants.NotesRequestParameters.COMMENT;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.PostNotesData;
import com.allianz.ta.vega.data.constants.NoteCategory;
import com.allianz.ta.vega.requests.NotesRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.JsonUtils;
import java.util.Collections;
import java.util.List;
import org.testng.annotations.Test;

public class PostNotesNegativeTest {

  private final NotesRequest apiNotes = new TravelClaimsApiProvider().getNotesRequest();

  @Test(
      description = "Check error response when required field is missing",
      dataProvider = "getRequiredField",
      dataProviderClass = PostNotesData.class)
  public void requiredFieldIsMissingTest(String requiredField) {
    String requestBody = JsonUtils.serialize(List.of(generateNote()));
    requestBody = JsonUtils.removeFieldByJsonPath(requestBody, requiredField);
    apiNotes
        .postNotes(generateRandomString(11), requestBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(requiredField));
  }

  @Test(description = "Check error response when empty request array provided")
  public void emptyArrayInTheRequestTest() {
    String requestBody = JsonUtils.serialize(Collections.emptyList());
    apiNotes
        .postNotes(generateRandomString(11), requestBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("[]")
                .validationRule(String.format(VR_MIN_ARRAY_ITEMS, 1)));
  }

  @Test(
      description = "Check error response when azClaimNumber has invalid length",
      dataProvider = "getClaimNumberInvalidLengthWithRule",
      dataProviderClass = PostNotesData.class)
  public void claimNumberHasInvalidLengthTest(String azClaimNumber, String rule) {
    String requestBody = JsonUtils.serialize(List.of(generateNote()));
    apiNotes
        .postNotes(azClaimNumber, requestBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE004).invalidParameter(AZ_CLAIM_NUMBER).validationRule(rule));
  }

  @Test(
      description = "Check error response when azClaimNumber has invalid length",
      dataProvider = "getFieldInvalidLengthWithRule",
      dataProviderClass = PostNotesData.class)
  public void commentHasInvalidLengthTest(String comment, String rule) {
    String requestBody = JsonUtils.serialize(List.of(generateNote().withComment(comment)));
    apiNotes
        .postNotes(generateRandomString(11), requestBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE004).invalidParameter(COMMENT).validationRule(rule));
  }

  @Test(description = "Check error response when category has unsupported value")
  public void categoryHasUnsupportedValueTest() {
    String requestBody =
        JsonUtils.serialize(List.of(generateNote().withCategory("custom_comment")));
    apiNotes
        .postNotes(generateRandomString(11), requestBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014).invalidParameter(CATEGORY).supportedValues(NoteCategory.values()));
  }

  @Test(description = "Check error response when category has empty value")
  public void categoryHasEmptyValueTest() {
    String requestBody = JsonUtils.serialize(List.of(generateNote().withCategory("")));
    apiNotes
        .postNotes(generateRandomString(11), requestBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE014).invalidParameter(CATEGORY).supportedValues(NoteCategory.values()));
  }

  @Test(description = "Check error response when claim not found")
  public void claimNotFoundTest() {
    String requestBody = JsonUtils.serialize(List.of(generateNote()));
    apiNotes
        .postNotes("00000000000", requestBody)
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(AZ_CLAIM_NUMBER));
  }
}
