package com.allianz.ta.vega.steps;

import static com.allianz.ta.vega.data.constants.DocumentType.HSPOI;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.CLAIM_TYPE_CODE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.COUNTRY_OF_RESIDENCE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.EVENT_CODE;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.TCCData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.tcc.model.associations.Configuration;
import com.allianz.tcc.model.associations.Keys;
import com.allianz.tcc.model.associations.TCCAssociationsCreateRequestModel;
import com.allianz.tcc.model.associations.TCCAssociationsCreateResponseModel;
import com.allianz.tcc.requests.TCCClient;
import com.allianz.utils.JsonUtils;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public class TCCSteps {

  private final TCCClient tccClient = new TCCClient();
  private TCCResponseInformation tccResponseInformation;

  public TCCSteps prepareDataInDB(String requestBody) {
    return prepareDataInDB(requestBody, false, HSPOI.name(), null);
  }

  public TCCSteps prepareDataInDB(String requestBody, String businessUnit) {
    return prepareDataInDB(requestBody, false, HSPOI.name(), businessUnit);
  }

  public TCCSteps prepareDataInDB(
      String requestBody, boolean documentIsRequired, String type, String businessUnit) {
    String eventCode = String.valueOf(JsonUtils.getFieldValueJsonPath(requestBody, EVENT_CODE));
    String countyOfResidence =
        String.valueOf(JsonUtils.getFieldValueJsonPath(requestBody, COUNTRY_OF_RESIDENCE));
    String claimTypeCode =
        String.valueOf(JsonUtils.getFieldValueJsonPath(requestBody, CLAIM_TYPE_CODE));
    ContractCategory contractCategory =
        PostClaimsData.getContractCategory(
            String.valueOf(JsonUtils.getFieldValueJsonPath(requestBody, CONTRACT_NUMBER)));

    String mappingId =
        tccClient
            .mappings()
            .postMappings(TCCData.getMapping())
            .is201WithSuccessScheme()
            .getMappingId();
    String formTemplateId =
        tccClient
            .forms()
            .create(TCCData.getFormTemplate())
            .is201WithSuccessScheme()
            .getFormTemplateId();
    String documentTemplateId =
        tccClient.documents().getDocumentTemplateByType(type).getDocumentTemplateIds().get(0);

    String businessRulesId =
        tccClient
            .businessRules()
            .create(TCCData.getBusinessRules())
            .is201WithSuccessScheme()
            .getBusinessRulesId();
    TCCAssociationsCreateResponseModel[] associationsResponse =
        tccClient
            .associations()
            .create(
                initAssociationsCreateRequestModel(
                    mappingId,
                    formTemplateId,
                    businessRulesId,
                    documentTemplateId,
                    eventCode,
                    countyOfResidence,
                    claimTypeCode,
                    contractCategory,
                    businessUnit))
            .is200WithSuccessScheme()
            .getResponseModel();
    tccResponseInformation =
        new TCCResponseInformation(
            mappingId, formTemplateId, documentTemplateId, businessRulesId, associationsResponse);

    return this;
  }

  public TCCSteps clearBusinessRule() {
    tccClient.businessRules().delete(tccResponseInformation.getBusinessRulesId()).is200();
    return this;
  }

  public TCCSteps clearFormTemplate() {
    tccClient.forms().delete(tccResponseInformation.getFormTemplateId()).is200();
    return this;
  }

  public TCCSteps clearMapping() {
    tccClient.mappings().deleteMappings(tccResponseInformation.getMappingId()).is200();
    return this;
  }

  public TCCSteps clearAssociation() {
    tccClient
        .associations()
        .delete(JsonUtils.serialize(tccResponseInformation.getAssociationResponse()))
        .is200();
    return this;
  }

  public TCCSteps clearResponseInformation() {
    tccResponseInformation = null;
    return this;
  }

  public void clearDataInDB() {
    if (tccResponseInformation != null) {
      clearAssociation();
      clearFormTemplate();
      clearMapping();
      clearResponseInformation();
    }
  }

  private TCCAssociationsCreateRequestModel initAssociationsCreateRequestModel(
      String mappingId,
      String formTemplateId,
      String businessRuleId,
      String documentTemplateId,
      String eventCode,
      String countryCode,
      String claimTypeCode,
      ContractCategory contractCategory,
      String businessUnit) {
    return new TCCAssociationsCreateRequestModel(
        new Configuration(
            mappingId, List.of(documentTemplateId), List.of(businessRuleId), formTemplateId),
        new Keys(
            List.of(eventCode),
            List.of(claimTypeCode),
            List.of(countryCode),
            List.of(String.valueOf(contractCategory)),
            businessUnit == null ? null : List.of(businessUnit)));
  }

  @Getter
  @AllArgsConstructor
  public static class TCCResponseInformation {
    private String mappingId;
    private String formTemplateId;
    private String documentTemplate;
    private String businessRulesId;
    private TCCAssociationsCreateResponseModel[] associationResponse;
  }
}
