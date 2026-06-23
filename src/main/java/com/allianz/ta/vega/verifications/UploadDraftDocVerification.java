package com.allianz.ta.vega.verifications;

import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.utils.Waiter;
import com.allianz.verifications.ApiVerification;
import io.restassured.response.Response;
import java.time.Duration;
import java.util.concurrent.TimeoutException;
import lombok.extern.slf4j.Slf4j;
import org.testng.Assert;

@Slf4j
public class UploadDraftDocVerification extends ApiVerification<UploadDraftDocVerification> {
  public UploadDraftDocVerification(Response response) {
    super(response);
  }

  public void checkUploadedDraftDocWithWaiter(String draftDocumentId) {
    Waiter<GetDraftDocDownloadLinkVerification> waiter =
        new Waiter<GetDraftDocDownloadLinkVerification>()
            .poll(Duration.ofSeconds(10), 1000)
            .method(
                () ->
                    new TravelClaimsApiProvider()
                        .getDraftDocRequest()
                        .getDraftDocDownloadLink(draftDocumentId))
            .until(response -> response.getResponse().getStatusCode() == 200);
    try {
      waiter.execute();
    } catch (TimeoutException e) {
      log.info("No draft-document: {}", draftDocumentId);
      Assert.assertNotNull(waiter.getLatestResult());
      Assert.fail(
          "Couldn't wait until draft-document uploaded - NO document found by draftDocumentId");
    }
  }
}
