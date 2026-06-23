package com.allianz.ta.vega.data;

import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ScheduledTasksRequestParameters.COMMENT;
import static com.allianz.ta.vega.data.constants.ScheduledTasksRequestParameters.TYPE;
import static com.allianz.utils.StringUtils.generateRandomString;

import com.allianz.ta.vega.data.constants.ScheduledTaskType;
import com.allianz.ta.vega.models.scheduledtask.ScheduledTask;
import com.allianz.utils.ListUtils;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.datafaker.Faker;
import org.testng.annotations.DataProvider;

public class PostScheduledTasksData {

  private static final Faker FAKER = new Faker();

  @DataProvider
  public static Iterator<String> getAllScheduledTasksType() {
    return Arrays.stream(ScheduledTaskType.values()).map(ScheduledTaskType::name).iterator();
  }

  @DataProvider
  public static Iterator<String> getRequiredField() {
    return List.of(TYPE, COMMENT).iterator();
  }

  @DataProvider
  public static Object[][] getFieldsWithMaxLength() {
    return new Object[][] {
      {TYPE, 5},
      {COMMENT, 1600},
    };
  }

  @DataProvider
  public static Iterator<String> getFieldsNotEnoughLength() {
    return List.of(TYPE, COMMENT).iterator();
  }

  @DataProvider
  public static Object[][] getClaimNumberInvalidLengthWithRule() {
    return new Object[][] {
      {generateRandomString(10), String.format(VR_MIN_LENGTH, 11)},
      {generateRandomString(13), String.format(VR_MAX_LENGTH, 12)},
    };
  }

  public static ScheduledTask generateScheduledTask() {
    return new ScheduledTask(
        ListUtils.getRandomObject(ScheduledTaskType.values()).name(), FAKER.lorem().sentence());
  }
}
