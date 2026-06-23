package com.allianz.ta.vega.verifications;

import static org.assertj.core.api.Assertions.assertThat;

import com.allianz.ta.vega.data.constants.DocumentType;
import com.allianz.ta.vega.models.documentrequirements.response.DocumentRequirementsResponse;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.ListUtils;
import com.allianz.verifications.BFIVerification;
import com.google.gson.JsonSyntaxException;
import io.restassured.response.Response;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

public class DocumentRequirementsVerification
    extends BFIVerification<DocumentRequirementsVerification> {

  private static final String SCHEME_PATH_200 =
      "schemes/documentrequirements/get/200_response_scheme.json";

  private DocumentRequirementsResponse[] responseModel;

  public DocumentRequirementsVerification(Response response) {
    super(response, SCHEME_PATH_200);
    try {
      responseModel =
          JsonUtils.deserialize(getResponseBody(), DocumentRequirementsResponse[].class);
      if (responseModel == null) {
        deserializeToErrorResponseModel();
      }
    } catch (JsonSyntaxException e) {
      deserializeToErrorResponseModel();
    }
  }

  public DocumentRequirementsVerification checkAllDocumentTypesMatchesRequest(DocumentType type) {
    List<String> documentTypes =
        Arrays.stream(responseModel).map(entry -> entry.getType()).collect(Collectors.toList());
    assertThat(documentTypes)
        .as("Expected at least one document requirement for type %s", type)
        .isNotEmpty();
    assertThat(documentTypes).allMatch(c -> c.equals(type.name()));
    return this;
  }

  public DocumentRequirementsVerification checkIsEmpty() {
    checkIsEmpty(responseModel);
    return this;
  }

  public List<String> getRequiredDocumentsTemplates() {
    return Arrays.stream(responseModel)
        .filter(d -> Boolean.TRUE.equals(d.isRequired()))
        .map(DocumentRequirementsResponse::getDocumentTemplateId)
        .collect(Collectors.toList());
  }

  public List<String> getNonRequiredDocumentsTemplates() {
    return Arrays.stream(responseModel)
        .filter(d -> Boolean.FALSE.equals(d.isRequired()))
        .map(DocumentRequirementsResponse::getDocumentTemplateId)
        .collect(Collectors.toList());
  }

  public String getAnyDocumentTemplate() {
    List<String> documentTemplates =
        Arrays.stream(responseModel)
            .map(DocumentRequirementsResponse::getDocumentTemplateId)
            .collect(Collectors.toList());

    return ListUtils.getRandomObject(documentTemplates);
  }

  public List<String> getRequiredDocumentsTypes() {
    return Arrays.stream(responseModel)
        .filter(d -> Boolean.TRUE.equals(d.isRequired()))
        .map(DocumentRequirementsResponse::getType)
        .collect(Collectors.toList());
  }

  public String getDocumentTypeBasedOnTemplateId(String templateId) {
    return Arrays.stream(responseModel)
        .filter(d -> d.getDocumentTemplateId().equals(templateId))
        .map(DocumentRequirementsResponse::getType)
        .findFirst()
        .orElseThrow(
            () ->
                new NoSuchElementException(
                    "Can not find document type based on the documentTemplateId - " + templateId));
  }
}
