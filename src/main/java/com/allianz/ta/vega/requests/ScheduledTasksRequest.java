package com.allianz.ta.vega.requests;

import com.allianz.ta.vega.verifications.PostScheduledTasksVerification;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class ScheduledTasksRequest extends TravelClaimsBaseRequest {
  ScheduledTasksRequest() {
    super();
  }

  public PostScheduledTasksVerification postScheduledTasks(
      String azClaimNumber, String body, String contentType) {
    log.info("Making POST call to: {}", String.format(Endpoints.SCHEDULED_TASKS, azClaimNumber));
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .contentType(contentType)
            .body(body)
            .post(String.format(Endpoints.SCHEDULED_TASKS, azClaimNumber));
    return new PostScheduledTasksVerification(response);
  }

  public PostScheduledTasksVerification postScheduledTasks(String azClaimNumber, String body) {
    return postScheduledTasks(azClaimNumber, body, ContentType.JSON.toString());
  }
}
