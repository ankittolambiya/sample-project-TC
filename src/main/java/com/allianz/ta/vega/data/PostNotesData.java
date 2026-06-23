package com.allianz.ta.vega.data;

import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.NotesRequestParameters.CATEGORY;
import static com.allianz.ta.vega.data.constants.NotesRequestParameters.COMMENT;
import static com.allianz.utils.StringUtils.generateRandomString;

import com.allianz.ta.vega.data.constants.NoteCategory;
import com.allianz.ta.vega.models.notes.Note;
import com.allianz.utils.ListUtils;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.datafaker.Faker;
import org.testng.annotations.DataProvider;

public class PostNotesData {

  private static final Faker FAKER = new Faker();

  @DataProvider
  public static Iterator<String> getAllNoteCategories() {
    return Arrays.stream(NoteCategory.values()).map(NoteCategory::toString).iterator();
  }

  @DataProvider
  public static Iterator<String> getRequiredField() {
    return List.of(CATEGORY, COMMENT).iterator();
  }

  @DataProvider
  public static Object[][] getFieldInvalidLengthWithRule() {
    return new Object[][] {
      {"", String.format(VR_MIN_LENGTH, 1)},
      {generateRandomString(1601), String.format(VR_MAX_LENGTH, 1600)},
    };
  }

  @DataProvider
  public static Object[][] getClaimNumberInvalidLengthWithRule() {
    return new Object[][] {
      {generateRandomString(10), String.format(VR_MIN_LENGTH, 11)},
      {generateRandomString(13), String.format(VR_MAX_LENGTH, 12)},
    };
  }

  public static Note generateNote() {
    return new Note(
        ListUtils.getRandomObject(NoteCategory.values()).toString(), FAKER.lorem().sentence());
  }
}
