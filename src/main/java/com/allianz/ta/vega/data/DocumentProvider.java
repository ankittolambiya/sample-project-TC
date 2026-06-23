package com.allianz.ta.vega.data;

import static com.allianz.ta.vega.data.constants.DocumentSample.RTF;

import com.allianz.exceptions.TestDataProcessingException;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.document.uploadlink.Document;
import com.allianz.utils.ListUtils;
import java.io.File;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;

@Slf4j
public class DocumentProvider {

  private static final DocumentSample DOC = getRandomDoc();
  private static final Faker FAKER = new Faker();
  public static final String NON_EXISTING_TEMPLATE_DOCUMENT =
      "b2d4247c-ce10-11ed-afa1-0242ac120002";
  public static final String CLAIM_SUMMARY_TEMPLATE_ID = "07bd0934-2861-45f0-b96e-d5af30853d0d";

  public static final Document DOCUMENT_MODEL_NON_EXISTING_TEMPLATE =
      Document.builder()
          .templateId(NON_EXISTING_TEMPLATE_DOCUMENT)
          .name(FAKER.file().fileName())
          .extension(DOC.name().toLowerCase())
          .sizeInBytes(DOC.getSizeInBites())
          .build();

  public static File getDocument(DocumentSample doc) {
    try {
      return new File(
          PostUploadLinkData.class.getClassLoader().getResource(doc.getPathToFile()).toURI());
    } catch (URISyntaxException e) {
      log.error("Couldn't find file in a resource package");
      throw new TestDataProcessingException("Can't find resource " + doc.getPathToFile());
    }
  }

  public static DocumentSample getRandomDoc() {
    // .rtf extension was skipped in E2E test because this test case is not working via Jenkins.
    // but there is possible to test it locally if it needs.
    return ListUtils.getRandomObject(
        Arrays.stream(DocumentSample.values())
            .filter(documentSample -> !documentSample.equals(RTF))
            .collect(Collectors.toList()));
  }
}
