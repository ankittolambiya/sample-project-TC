package com.allianz.ta.vega.requests;

import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.CLAIM_TYPE_CODE;
import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.CONTRACT_NUMBER_TYPE;
import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.COUNTRY_OF_RESIDENCE;
import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.DOCUMENT_TYPE;
import static com.allianz.ta.vega.data.constants.GetDocumentRequirementsParameters.EVENT_CODE;
import static com.allianz.ta.vega.data.constants.PostClaimTransitionParameters.IS_REIMBURSEMENT_FEE_CHANGE;
import static com.allianz.ta.vega.requests.TravelClaimsBaseRequest.Endpoints.DOCUMENT_REQUIREMENTS;

import com.allianz.requests.requestbuilders.RequestBuilder;
import com.allianz.ta.vega.data.constants.DocumentType;
import com.allianz.ta.vega.verifications.DocumentRequirementsVerification;
import com.allianz.utils.JsonUtils;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class DocumentRequirementsRequest extends TravelClaimsBaseRequest {

  DocumentRequirementsRequest() {
    super();
  }

  public DocumentRequirementsBuilder documentRequirementsBuilder() {
    return new DocumentRequirementsBuilder();
  }

  private DocumentRequirementsVerification getDocumentRequirements(Map<String, Object> params) {
    log.info("GET Document Requirements with params {}", params);
    Response response =
        RestAssured.given()
            .spec(requestSpecification)
            .queryParams(params)
            .get(DOCUMENT_REQUIREMENTS)
            .andReturn();

    return new DocumentRequirementsVerification(response);
  }

  public class DocumentRequirementsBuilder extends RequestBuilder {
    public DocumentRequirementsBuilder() {
      super();
    }

    public DocumentRequirementsBuilder claimTypeCode(String value) {
      addQueryParameter(CLAIM_TYPE_CODE, value);
      return this;
    }

    public DocumentRequirementsBuilder eventCode(String value) {
      addQueryParameter(EVENT_CODE, value);
      return this;
    }

    public DocumentRequirementsBuilder countryOfResidence(String value) {
      addQueryParameter(COUNTRY_OF_RESIDENCE, value);
      return this;
    }

    public DocumentRequirementsBuilder contractNumber(String value) {
      addQueryParameter(CONTRACT_NUMBER, value);
      return this;
    }

    public DocumentRequirementsBuilder contractNumberType(String value) {
      addQueryParameter(CONTRACT_NUMBER_TYPE, value);
      return this;
    }

    public DocumentRequirementsBuilder documentType(DocumentType value) {
      addQueryParameter(DOCUMENT_TYPE, value);
      return this;
    }

    public DocumentRequirementsBuilder setFieldsFromBody(String requestBody) {

      return this.claimTypeCode(
              JsonUtils.getFieldValueJsonPath(requestBody, "claimTypeCode").toString())
          .eventCode(JsonUtils.getFieldValueJsonPath(requestBody, "event.eventCode").toString())
          .countryOfResidence(
              JsonUtils.getFieldValueJsonPath(requestBody, "countryOfResidence").toString())
          .contractNumber(JsonUtils.getFieldValueJsonPath(requestBody, "contractNumber").toString())
          .contractNumberType(
              JsonUtils.getFieldValueJsonPath(requestBody, "contractNumberType").toString());
    }

    public DocumentRequirementsBuilder isReimbursementFeeChange(Boolean value) {
      addQueryParameter(IS_REIMBURSEMENT_FEE_CHANGE, value);
      return this;
    }

    @Override
    public DocumentRequirementsVerification performRequest() {
      return getDocumentRequirements(getQueryParameters());
    }
  }
}
