package com.allianz.ta.vega.requests;

import static io.restassured.RestAssured.given;

import com.allianz.ta.vega.verifications.GetNotesVerification;
import com.allianz.ta.vega.verifications.PostNotesVerification;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class NotesRequest extends TravelClaimsBaseRequest {

  NotesRequest() {
    super();
  }

  public PostNotesVerification postNotes(String azClaimNumber, String body, String contentType) {
    log.info("Making POST call to: {}", String.format(Endpoints.NOTES, azClaimNumber));
    Response response =
        given()
            .spec(requestSpecification)
            .contentType(contentType)
            .body(body)
            .post(String.format(Endpoints.NOTES, azClaimNumber));
    return new PostNotesVerification(response);
  }

  public PostNotesVerification postNotes(String azClaimNumber, String body) {
    return postNotes(azClaimNumber, body, ContentType.JSON.toString());
  }

  public GetNotesVerification getClaimNotesByClaimNumber(String claimNumber) {
    Response response = get(String.format(Endpoints.NOTES, claimNumber));
    return new GetNotesVerification(response);
  }
}
