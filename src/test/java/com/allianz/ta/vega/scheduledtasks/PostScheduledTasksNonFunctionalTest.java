package com.allianz.ta.vega.scheduledtasks;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_JSON_CONTENT_TYPE;
import static com.allianz.constants.requestenums.ErrorCode.CE002;
import static com.allianz.constants.requestenums.ErrorCode.CE016;
import static com.allianz.ta.vega.data.PostNotesData.generateNote;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.builders.ErrorBuilder.error;

import com.allianz.ta.vega.requests.ScheduledTasksRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.JsonUtils;
import io.restassured.http.ContentType;
import java.util.List;
import org.testng.annotations.Test;

public class PostScheduledTasksNonFunctionalTest {

  private final ScheduledTasksRequest api =
      new TravelClaimsApiProvider().getScheduledTasksRequest();

  @Test(description = "Check error response when empty body provided")
  public void emptyBodyTest() {
    api.postScheduledTasks(generateRandomString(11), "")
        .is400WithErrorScheme()
        .consistOfError(error(CE002));
  }

  @Test(description = "Check error response when invalid Content-Type header provided")
  public void invalidContentTypeTest() {
    String requestBody = JsonUtils.serialize(List.of(generateNote()));
    api.postScheduledTasks(generateRandomString(11), requestBody, ContentType.TEXT.toString())
        .is415WithErrorScheme()
        .consistOfError(error(CE016).validationRule(VALIDATION_RULE_JSON_CONTENT_TYPE));
  }
}
