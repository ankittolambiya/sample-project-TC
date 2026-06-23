package com.allianz.ta.vega.data;

import static com.allianz.ta.vega.data.constants.AssessmentDetailsParameters.FEEDBACK;
import static com.allianz.ta.vega.data.constants.AssessmentDetailsParameters.STATUS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.utils.StringUtils.generateRandomString;

import com.allianz.ta.vega.data.constants.AssessmentDetailsStatus;
import com.allianz.ta.vega.models.assessmentdetails.post.PostAssessmentDetailsRequestModel;
import com.allianz.utils.ListUtils;
import java.util.Iterator;
import java.util.List;
import net.datafaker.Faker;
import org.testng.annotations.DataProvider;

public class PostAssessmentDetailsData {
  private static final Faker FAKER = new Faker();
  public static final String LOCATION_HEADER_PATTERN = "/assessmentdetails/%s";

  public static PostAssessmentDetailsRequestModel getRequestModel() {
    return PostAssessmentDetailsRequestModel.builder()
        .status(ListUtils.getRandomObject(AssessmentDetailsStatus.values()).name())
        .feedback(FAKER.lorem().sentence())
        .build();
  }

  @DataProvider
  public Iterator<String> getRequiredFields() {
    return List.of(STATUS, FEEDBACK).iterator();
  }

  @DataProvider
  public static Object[][] getInvalidAzClaimNumber() {
    return new Object[][] {
      {generateRandomString(10), String.format(VR_MIN_LENGTH, 11)},
      {generateRandomString(13), String.format(VR_MAX_LENGTH, 12)}
    };
  }

  @DataProvider
  public Object[][] getFieldsWithLessThanMinLength() {
    return new Object[][] {{FEEDBACK, 0}};
  }
}
