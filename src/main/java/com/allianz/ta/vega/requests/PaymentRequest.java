package com.allianz.ta.vega.requests;

import static io.restassured.RestAssured.given;

import com.allianz.ta.vega.verifications.PostPaymentVerification;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class PaymentRequest extends TravelClaimsBaseRequest {

  PaymentRequest() {
    super();
  }

  PaymentRequest(String clientId, String clientSecret) {
    super(clientId, clientSecret);
  }

  public PostPaymentVerification postPayment(
      String azClaimNumber, String body, ContentType contentType) {
    log.info("Making POST call to {}", String.format(Endpoints.PAYMENT, azClaimNumber));
    Response response =
        given()
            .spec(requestSpecification)
            .contentType(contentType)
            .body(body)
            .post(String.format(Endpoints.PAYMENT, azClaimNumber));
    return new PostPaymentVerification(response);
  }
}
