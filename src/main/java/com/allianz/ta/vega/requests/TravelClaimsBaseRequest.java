package com.allianz.ta.vega.requests;

import com.allianz.requests.BFIRequest;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public abstract class TravelClaimsBaseRequest extends BFIRequest {

  public static String CLIENT_ID = "travel_claim_username";
  public static String CLIENT_SECRET = "travel_claim_password";

  protected TravelClaimsBaseRequest() {
    this(CLIENT_ID, CLIENT_SECRET);
  }

  protected TravelClaimsBaseRequest(String clientId, String clientSecret) {
    super(clientId, clientSecret);
  }

  static class Endpoints {
    protected static final String RESOURCE_PATH = "/Travel/Claims/1.0";
    protected static final String TEMPLATES_RESOURCE_PATH = "/Travel/Claims/Templates/1.0";
    protected static final String CLAIMS = RESOURCE_PATH + "/claims";
    protected static final String CLAIM_BY_NUMBER = CLAIMS + "/%s";
    protected static final String TRANSITION = CLAIM_BY_NUMBER + "/transition";
    protected static final String DOCUMENT_UPLOAD_LINK = CLAIM_BY_NUMBER + "/documents/upload-link";
    protected static final String DOCUMENT_DOWNLOAD_LINK =
        CLAIM_BY_NUMBER + "/documents/%s/download-link";
    protected static final String DRAFT_DOCUMENT = RESOURCE_PATH + "/draft-documents/%s";
    protected static final String DRAFT_DOC_UPLOAD_LINK =
        RESOURCE_PATH + "/draft-documents/upload-link";
    protected static final String DRAFT_DOC_DOWNLOAD_LINK = DRAFT_DOCUMENT + "/download-link";
    protected static final String DRAFT_DOC_TRANSITION =
        RESOURCE_PATH + "/draft-documents/transition";
    protected static final String NOTES = CLAIM_BY_NUMBER + "/notes";
    protected static final String SCHEDULED_TASKS = CLAIM_BY_NUMBER + "/scheduled-tasks";
    protected static final String COMMUNICATION = CLAIM_BY_NUMBER + "/communication";
    protected static final String EVENTS = CLAIM_BY_NUMBER + "/events";
    protected static final String PAYMENT = EVENTS + "/payment";
    protected static final String DOCUMENTS_DOCUMENT_TYPE =
        CLAIM_BY_NUMBER + "/documents/%s/document-type";
    protected static final String ASSESSMENT_DETAILS = CLAIM_BY_NUMBER + "/assessmentdetails";
    protected static final String ASSESSMENT_DETAILS_ASSESSMENT_ID = ASSESSMENT_DETAILS + "/%s";
    protected static final String SEARCH_CLAIMS = RESOURCE_PATH + "/search/claims";
    protected static final String DOCUMENT_REQUIREMENTS =
        TEMPLATES_RESOURCE_PATH + "/documentrequirements";
  }
}
