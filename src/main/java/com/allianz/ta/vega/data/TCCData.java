package com.allianz.ta.vega.data;

import static com.allianz.utils.DataUtils.buildEnvPath;

import com.allianz.utils.FilesUtils;
import com.allianz.utils.JsonUtils;
import org.apache.commons.lang3.StringUtils;

public class TCCData {

  private static final String FOLDER_PATH = "src/main/resources/data/configuration/";

  private static final String DOCUMENT_TEMPLATE =
      buildEnvPath(FOLDER_PATH + "DocumentTemplate.json");
  private static final String MAPPING = buildEnvPath(FOLDER_PATH + "Mapping.txt");
  private static final String BUSINESS_RULES = buildEnvPath(FOLDER_PATH + "Businessrules.txt");
  private static final String FORM_TEMPLATE = buildEnvPath(FOLDER_PATH + "FormTemplate.json");

  public static String getMapping() {
    return FilesUtils.readResource(StringUtils.removeStart(MAPPING, "src/main/resources/"));
  }

  public static String getBusinessRules() {
    return FilesUtils.readResource(StringUtils.removeStart(BUSINESS_RULES, "src/main/resources/"));
  }

  public static String getDocumentTemplate() {
    return JsonUtils.extractFromFile(DOCUMENT_TEMPLATE);
  }

  public static String getDocumentIsRequiredTemplate() {
    return JsonUtils.changeFieldValueJsonPath(getDocumentTemplate(), "required", true);
  }

  public static String getFormTemplate() {
    return JsonUtils.extractFromFile(FORM_TEMPLATE);
  }
}
