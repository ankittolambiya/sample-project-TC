package com.allianz.ta.vega.payment;

import static com.allianz.ta.vega.data.GetClaimsData.VALID_CLAIM_NUMBER;
import static com.allianz.ta.vega.data.constants.PostPaymentParameters.CURRENCY;

import com.allianz.ta.vega.data.PostPaymentData;
import com.allianz.ta.vega.requests.PaymentRequest;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.JsonUtils;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

public class PostPaymentTest {

  private final PaymentRequest paymentApi = new TravelClaimsApiProvider().getPaymentRequest();

  @Test(description = "Post payment event with all the fields")
  public void postPaymentAllFields() {
    String requestBody = PostPaymentData.getPostPaymentAllFields();
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, CURRENCY, PostPaymentData.getRandomCurrency());
    paymentApi.postPayment(VALID_CLAIM_NUMBER, modifiedBody, ContentType.JSON).is202WithNoBody();
  }

  @Test(description = "Post payment event with only the required fields")
  public void postPaymentOnlyRequiredFields() {
    String requestBody = PostPaymentData.getPostPaymentOnlyRequiredFields();
    paymentApi.postPayment(VALID_CLAIM_NUMBER, requestBody, ContentType.JSON).is202WithNoBody();
  }
}
