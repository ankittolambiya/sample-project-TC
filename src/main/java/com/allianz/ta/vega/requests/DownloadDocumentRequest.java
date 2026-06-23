package com.allianz.ta.vega.requests;

import static io.restassured.RestAssured.given;

import com.allianz.requests.BaseRequest;
import com.allianz.requests.auth.NoAuthManager;
import com.allianz.ta.vega.verifications.DocumentDownloadVerification;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class DownloadDocumentRequest extends BaseRequest {

  DownloadDocumentRequest(String baseUrl) {
    super(baseUrl, new NoAuthManager());
  }

  public DocumentDownloadVerification downloadDocumentByLink(String downloadLink) {
    log.info("Making GET call for download document by generated link {}", downloadLink);
    Response response =
        given().spec(requestSpecification).urlEncodingEnabled(false).get(downloadLink);
    return new DocumentDownloadVerification(response);
  }
}
