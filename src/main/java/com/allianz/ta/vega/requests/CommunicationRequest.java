package com.allianz.ta.vega.requests;

import static com.allianz.ta.vega.data.constants.PostCommunicationParameters.ADDITIONAL_DOCUMENTS;
import static com.allianz.ta.vega.data.constants.PostCommunicationParameters.ASYNC;
import static com.allianz.ta.vega.data.constants.PostCommunicationParameters.RECIPIENT_ID;
import static io.restassured.RestAssured.given;

import com.allianz.requests.requestbuilders.RequestBuilder;
import com.allianz.ta.vega.verifications.PostCommunicationVerification;
import com.allianz.utils.JsonUtils;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Arrays;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class CommunicationRequest extends TravelClaimsBaseRequest {

  CommunicationRequest() {
    super();
  }

  public PostCommunicationRequestBuilder builder() {
    return new PostCommunicationRequestBuilder();
  }

  public PostCommunicationVerification postCommunication(
      String azClaimNumber,
      Map<String, Object> queryParams,
      Map<String, Object> bodyParams,
      ContentType contentType) {

    RequestSpecification spec =
        given().spec(requestSpecification).contentType(contentType).queryParams(queryParams);
    if (!bodyParams.isEmpty()) {
      spec.body(JsonUtils.serialize(bodyParams));
    }
    log.info("Making POST call to {}", String.format(Endpoints.COMMUNICATION, azClaimNumber));
    Response response = spec.post(String.format(Endpoints.COMMUNICATION, azClaimNumber));

    return new PostCommunicationVerification(response);
  }

  public class PostCommunicationRequestBuilder extends RequestBuilder {
    private ContentType contentType = ContentType.JSON;
    private String azClaimNumber;

    public PostCommunicationRequestBuilder azClaimNumber(String azClaimNumber) {
      this.azClaimNumber = azClaimNumber;
      return this;
    }

    public PostCommunicationRequestBuilder async(String async) {
      addQueryParameter(ASYNC, async);
      return this;
    }

    public PostCommunicationRequestBuilder recipientId(String recipientId) {
      addBodyParameter(RECIPIENT_ID, recipientId);
      return this;
    }

    public PostCommunicationRequestBuilder additionalDocuments(String... documents) {
      addBodyParameter(ADDITIONAL_DOCUMENTS, Arrays.asList(documents));
      return this;
    }

    public PostCommunicationRequestBuilder contentType(ContentType contentType) {
      this.contentType = contentType;
      return this;
    }

    @Override
    public PostCommunicationVerification performRequest() {
      return postCommunication(
          azClaimNumber, getQueryParameters(), getBodyParameters(), contentType);
    }
  }
}
