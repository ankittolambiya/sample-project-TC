package com.allianz.ta.vega.scheduledtasks;

import static com.allianz.constants.requestenums.ErrorCode.CE003;
import static com.allianz.constants.requestenums.ErrorCode.CE004;
import static com.allianz.constants.requestenums.ErrorCode.CE019;
import static com.allianz.constants.requestenums.ErrorCode.CE029;
import static com.allianz.ta.vega.data.PostScheduledTasksData.generateScheduledTask;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_ARRAY_ITEMS;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ScheduledTasksRequestParameters.AZ_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.ScheduledTasksRequestParameters.TYPE;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.data.PostScheduledTasksData;
import com.allianz.ta.vega.requests.ScheduledTasksRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.JsonUtils;
import java.util.Collections;
import java.util.List;
import org.testng.annotations.Test;

public class PostScheduledTasksNegativeTest {

  private final ScheduledTasksRequest api =
      new TravelClaimsApiProvider().getScheduledTasksRequest();

  @Test(
      description = "Check error response when required field is missing",
      dataProvider = "getRequiredField",
      dataProviderClass = PostScheduledTasksData.class)
  public void requiredFieldIsMissingTest(String requiredField) {
    String requestBody = JsonUtils.serialize(List.of(generateScheduledTask()));
    requestBody = JsonUtils.removeFieldByJsonPath(requestBody, requiredField);
    api.postScheduledTasks(generateRandomString(11), requestBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE003).requiredParameter(requiredField));
  }

  @Test(description = "Check error response when empty request array provided")
  public void emptyArrayInTheRequestTest() {
    String requestBody = JsonUtils.serialize(Collections.emptyList());
    api.postScheduledTasks(generateRandomString(11), requestBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter("[]")
                .validationRule(String.format(VR_MIN_ARRAY_ITEMS, 1)));
  }

  @Test(
      description = "Check error response when azClaimNumber has invalid length",
      dataProvider = "getClaimNumberInvalidLengthWithRule",
      dataProviderClass = PostScheduledTasksData.class)
  public void claimNumberHasInvalidLengthTest(String azClaimNumber, String rule) {
    String requestBody = JsonUtils.serialize(List.of(generateScheduledTask()));
    api.postScheduledTasks(azClaimNumber, requestBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE004).invalidParameter(AZ_CLAIM_NUMBER).validationRule(rule));
  }

  @Test(
      description = "Check error response when parameter has exceeded length",
      dataProvider = "getFieldsWithMaxLength",
      dataProviderClass = PostScheduledTasksData.class)
  public void parameterHasExceededLengthValueTest(String field, int length) {
    String requestBody = JsonUtils.serialize(List.of(generateScheduledTask()));
    requestBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, field, generateRandomString(length + 1));
    api.postScheduledTasks(generateRandomString(11), requestBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004)
                .invalidParameter(field)
                .validationRule(String.format(VR_MAX_LENGTH, length)));
  }

  @Test(
      description = "Check error response when parameter has less the min length",
      dataProvider = "getFieldsNotEnoughLength",
      dataProviderClass = PostScheduledTasksData.class)
  public void parameterHasLessTheMinnLengthValueTest(String field) {
    String requestBody = JsonUtils.serialize(List.of(generateScheduledTask()));
    requestBody = JsonUtils.changeFieldValueJsonPath(requestBody, field, "");
    api.postScheduledTasks(generateRandomString(11), requestBody)
        .is400WithErrorScheme()
        .consistOfError(
            error(CE004).invalidParameter(field).validationRule(String.format(VR_MIN_LENGTH, 1)));
  }

  @Test(description = "Check error response when type has value mismatching teh datalist")
  public void typeHasMismatchDataListValueTest() {
    String requestBody = JsonUtils.serialize(List.of(generateScheduledTask().withType("QQQQQ")));
    api.postScheduledTasks(generateRandomString(11), requestBody)
        .is400WithErrorScheme()
        .consistOfError(error(CE029).invalidParameter(TYPE));
  }

  @Test(description = "Check error response when claim not found")
  public void claimNotFoundTest() {
    String requestBody = JsonUtils.serialize(List.of(generateScheduledTask()));
    api.postScheduledTasks("00000000000", requestBody)
        .is404WithErrorScheme()
        .consistOfError(error(CE019).invalidParameter(AZ_CLAIM_NUMBER));
  }
}
