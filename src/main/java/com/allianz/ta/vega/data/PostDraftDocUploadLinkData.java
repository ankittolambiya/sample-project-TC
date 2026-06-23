package com.allianz.ta.vega.data;

import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_KEEP_FORMAT_INT32;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_KEEP_TYPE_INTEGER;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAXIMUM_SIZE_VALUE;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MINIMUM_SIZE_VALUE;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MIN_LENGTH;

import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.document.uploadlink.Document;
import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkRequestModel;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkRequestModel;
import com.allianz.utils.StringUtils;
import java.util.Iterator;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.testng.annotations.DataProvider;

@Slf4j
public class PostDraftDocUploadLinkData {

  private static final Faker FAKER = new Faker();
  public static final String UNSUPPORTED_EXTENSION = "exe";

  public static DraftDocUploadLinkRequestModel generateDraftDocUploadLinkRequest(
      String documentTemplateId, DocumentSample doc) {
    return new DraftDocUploadLinkRequestModel(
        Document.builder()
            .templateId(documentTemplateId)
            .name(FAKER.file().fileName())
            .extension(doc.name().toLowerCase())
            .sizeInBytes(doc.getSizeInBites())
            .build());
  }

  public static DraftDocUploadLinkRequestModel generateDraftDocUploadLinkRequestWithAllFields(
      String documentTemplateId, DocumentSample doc, String description) {
    return new DraftDocUploadLinkRequestModel(
        Document.builder()
            .templateId(documentTemplateId)
            .name(FAKER.file().fileName())
            .extension(doc.name().toLowerCase())
            .sizeInBytes(doc.getSizeInBites())
            .description(description)
            .build());
  }

  public static String getExpectedDocumentName(DocumentUploadLinkRequestModel model) {
    return String.format(
        "%s.%s", model.getDocument().getName(), model.getDocument().getExtension());
  }

  @DataProvider
  public static Iterator<String> getAllRequiredParameters() {
    return List.of(
            "draftDocument",
            "draftDocument.templateId",
            "draftDocument.name",
            "draftDocument.extension",
            "draftDocument.sizeInBytes")
        .iterator();
  }

  @DataProvider
  public static Iterator<String> getOnlyStringRequiredParameters() {
    return List.of(
            "draftDocument.templateId",
            "draftDocument.name",
            "draftDocument.extension",
            "draftDocument.sizeInBytes")
        .iterator();
  }

  @DataProvider
  public static Object[][] getInvalidDocumentSizeInBytes() {
    return new Object[][] {
      {"1.2314", VR_KEEP_TYPE_INTEGER},
      {"asd", VR_KEEP_TYPE_INTEGER},
      {"-1", String.format(VR_MINIMUM_SIZE_VALUE, 1)},
      {"0", String.format(VR_MINIMUM_SIZE_VALUE, 1)},
      {"10485761", String.format(VR_MAXIMUM_SIZE_VALUE, 10485760)},
      {"2147483648", VR_KEEP_FORMAT_INT32}
    };
  }

  @DataProvider
  public static Object[][] getInvalidDescriptionLength() {
    return new Object[][] {
      {StringUtils.generateRandomString(0), String.format(VR_MIN_LENGTH, 1)},
      {StringUtils.generateRandomString(151), String.format(VR_MAX_LENGTH, 150)}
    };
  }
}
