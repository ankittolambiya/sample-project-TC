package com.allianz.ta.vega.verifications;

import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.utils.Waiter;
import com.allianz.verifications.ApiVerification;
import io.restassured.response.Response;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeoutException;
import lombok.extern.slf4j.Slf4j;
import org.testng.Assert;

@Slf4j
public class UploadDocumentVerification extends ApiVerification<UploadDocumentVerification> {

  TravelClaimsClaimsRequest travelClaimsRequest = new TravelClaimsApiProvider().getClaimsRequest();

  public UploadDocumentVerification(Response response) {
    super(response);
  }

  public void checkUploadedDocumentNameWithWaiter(String claimNumber, String expectedDocumentName) {
    Waiter<GetClaimsClaimNumberVerification> waiter =
        new Waiter<GetClaimsClaimNumberVerification>()
            .poll(Duration.ofSeconds(10), 1000)
            .method(() -> travelClaimsRequest.getClaimsByClaimNumber(claimNumber))
            .until(
                response -> {
                  List<String> documentNames =
                      Optional.ofNullable(
                              response
                                  .is200()
                                  .getResponse()
                                  .jsonPath()
                                  .getList("documents.documentName", String.class))
                          .orElse(List.of());
                  return documentNames.contains(expectedDocumentName);
                });
    try {
      waiter.execute();
    } catch (TimeoutException e) {
      log.info("No document: {}", expectedDocumentName);
      Assert.assertNotNull(waiter.getLatestResult());
      Assert.assertFalse(
          waiter.getLatestResult().getResponse().jsonPath().getList("documents").isEmpty(),
          "Couldn't wait until documents uploaded - Document's Array is Empty");
      Assert.assertEquals(
          waiter
              .getLatestResult()
              .getFieldJsonPath(
                  "$.documents[?(@.documentName=='" + expectedDocumentName + "')].documentName"),
          expectedDocumentName,
          "Couldn't wait until documents uploaded - Expected document is not present");
    }
  }

  public void checkUploadedDocumentNameWithWaiter(
      String claimNumber, String documentType, String expectedDocumentName) {
    String jsonPath =
        String.format("documents.findAll { it.documentType == '%s' }.documentName", documentType);
    Waiter<GetClaimsClaimNumberVerification> waiter =
        new Waiter<GetClaimsClaimNumberVerification>()
            .poll(Duration.ofSeconds(10), 1000)
            .method(() -> travelClaimsRequest.getClaimsByClaimNumber(claimNumber))
            .until(
                response -> {
                  if (response.getResponse().getStatusCode() != 200) {
                    return false;
                  }
                  List<String> documentNames =
                      response.getResponse().jsonPath().getList(jsonPath, String.class);
                  return documentNames != null && documentNames.contains(expectedDocumentName);
                });
    try {
      waiter.execute();
    } catch (TimeoutException e) {
      log.info("No document: {}", expectedDocumentName);
      Assert.assertNotNull(waiter.getLatestResult());
      Assert.assertFalse(
          waiter.getLatestResult().getResponse().jsonPath().getList("documents").isEmpty(),
          "Couldn't wait until documents uploaded - Document's Array is Empty");
      Assert.assertEquals(
          waiter
              .getLatestResult()
              .getFieldJsonPath("$.documents[?(@.documentType=='%s')].documentName"),
          expectedDocumentName,
          "Couldn't wait until documents uploaded - Expected document is not present");
    }
  }
}
