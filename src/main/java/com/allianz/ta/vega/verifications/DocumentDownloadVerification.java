package com.allianz.ta.vega.verifications;

import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.ta.vega.data.DocumentProvider;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.verifications.ApiVerification;
import io.restassured.response.Response;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.testng.Assert;

@Slf4j
public class DocumentDownloadVerification extends ApiVerification<DocumentDownloadVerification> {
  public DocumentDownloadVerification(Response response) {
    super(response);
  }

  public DocumentDownloadVerification isBodyNotEmpty() {
    assertThat(getResponseBody()).isNotBlank();
    return this;
  }

  public void checkDocumentIsEqualTo(DocumentSample document) {
    File file = DocumentProvider.getDocument(document);
    byte[] expectedBytesArray = new byte[(int) file.length()];
    try (FileInputStream inputStream = new FileInputStream(file)) {
      inputStream.read(expectedBytesArray);
    } catch (FileNotFoundException e) {
      log.info("No comparable file provided");
    } catch (IOException e) {
      log.info("Provided file could NOT convert to bytes array");
    }
    byte[] actualBytesArray = getResponse().getBody().asByteArray();
    Assert.assertEquals(
        expectedBytesArray, actualBytesArray, "Downloaded file is NOT equal to expected");
  }
}
