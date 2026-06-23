package com.allianz.ta.vega.requests;

import com.allianz.requests.IRequestProvider;

public class TravelClaimsApiProvider implements IRequestProvider {

  public TravelClaimsClaimsRequest getClaimsRequest() {
    return getRequest(new TravelClaimsClaimsRequest());
  }

  public ClaimTransitionRequest getClaimTransitionRequest() {
    return getRequest(new ClaimTransitionRequest());
  }

  public ClaimsModificationRequest getClaimsModificationRequest() {
    return getRequest(new ClaimsModificationRequest());
  }

  public TravelClaimsDocumentRequest getDocumentRequest() {
    return getRequest(new TravelClaimsDocumentRequest());
  }

  public TravelDraftDocumentRequest getDraftDocRequest() {
    return getRequest(new TravelDraftDocumentRequest());
  }

  public NotesRequest getNotesRequest() {
    return getRequest(new NotesRequest());
  }

  public ScheduledTasksRequest getScheduledTasksRequest() {
    return getRequest(new ScheduledTasksRequest());
  }

  public CommunicationRequest getCommunicationRequest() {
    return getRequest(new CommunicationRequest());
  }

  public PaymentRequest getPaymentRequest() {
    return getRequest(new PaymentRequest());
  }

  public PaymentRequest getCustomCredentialsPaymentRequest() {
    return getRequest(
        new PaymentRequest("travel_claim_no_do_username", "travel_claim_no_do_password"));
  }

  public DocumentTypeRequest getDocumentTypeRequest() {
    return getRequest(new DocumentTypeRequest());
  }

  public DocumentTypeRequest getDocumentTypeCustomCredentialsRequest() {
    return getRequest(
        new DocumentTypeRequest("travel_claim_no_do_username", "travel_claim_no_do_password"));
  }

  public PostAssessmentDetailsRequest getPostAssessmentDetailsRequest() {
    return getRequest(new PostAssessmentDetailsRequest());
  }

  public PutAssessmentDetailsRequest getPutAssessmentDetailsRequest() {
    return getRequest(new PutAssessmentDetailsRequest());
  }

  public SearchClaimsRequest getSearchClaimsRequest() {
    return getRequest(new SearchClaimsRequest());
  }

  public DocumentRequirementsRequest getDocumentRequirementsRequest() {
    return getRequest(new DocumentRequirementsRequest());
  }
}
