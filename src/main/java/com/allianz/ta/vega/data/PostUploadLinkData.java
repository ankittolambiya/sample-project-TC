package com.allianz.ta.vega.data;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_MIN_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_KEEP_TYPE_INTEGER;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.PostDocumentUploadLinkRequestFields.DOCUMENT;
import static com.allianz.ta.vega.data.constants.PostDocumentUploadLinkRequestFields.DOCUMENT_EXTENSION;
import static com.allianz.ta.vega.data.constants.PostDocumentUploadLinkRequestFields.DOCUMENT_NAME;
import static com.allianz.ta.vega.data.constants.PostDocumentUploadLinkRequestFields.DOCUMENT_SIZE_IN_BYTES;
import static com.allianz.ta.vega.data.constants.PostDocumentUploadLinkRequestFields.DOCUMENT_TEMPLATE_ID;
import static com.allianz.utils.StringUtils.generateRandomString;

import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.document.uploadlink.Document;
import com.allianz.ta.vega.models.document.uploadlink.DocumentUploadLinkRequestModel;
import java.util.Iterator;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.testng.annotations.DataProvider;

@Slf4j
public class PostUploadLinkData {

  private static final Faker FAKER = new Faker();

  public static final String UNSUPPORTED_EXTENSION = "exe";
  public static final String NON_EXISTING_CLAIM_NUMBER = "90234089888";

  public static DocumentUploadLinkRequestModel generateDocumentUploadLinkRequest(
      String documentTemplateId, DocumentSample doc) {
    return new DocumentUploadLinkRequestModel(
        Document.builder()
            .templateId(documentTemplateId)
            .name(FAKER.file().fileName())
            .extension(doc.name().toLowerCase())
            .sizeInBytes(doc.getSizeInBites())
            .build());
  }

  @DataProvider
  public static Iterator<String> getRequiredParameters() {
    return List.of(
            DOCUMENT,
            DOCUMENT_TEMPLATE_ID,
            DOCUMENT_NAME,
            DOCUMENT_EXTENSION,
            DOCUMENT_SIZE_IN_BYTES)
        .iterator();
  }

  @DataProvider
  public static Iterator<String> getRequiredStringParameters() {
    return List.of(DOCUMENT_TEMPLATE_ID, DOCUMENT_NAME, DOCUMENT_EXTENSION, DOCUMENT_SIZE_IN_BYTES)
        .iterator();
  }

  @DataProvider
  public static Object[][] getInvalidAzClaimNumber() {
    return new Object[][] {
      {generateRandomString(10), String.format(VALIDATION_RULE_MIN_LENGTH, 11)},
      {generateRandomString(13), String.format(VR_MAX_LENGTH, 12)}
    };
  }

  @DataProvider
  public static Object[][] getInvalidDocumentSizeInBytes() {
    return new Object[][] {
      {"1.2314", VR_KEEP_TYPE_INTEGER},
      {"asd", VR_KEEP_TYPE_INTEGER},
      {"0", "Minimum value is 1"},
      {"10485761", "Maximum value is 10485760"}
    };
  }
}
