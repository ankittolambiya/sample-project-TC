package com.allianz.ta.vega.data.constants;

public class PostClaimsRequestFields {

  public static final String CONTRACT_NUMBER = "contractNumber";
  public static final String BP_CONTRACT_NUMBER = "bpContractNumber";
  public static final String CONTRACT_NUMBER_TYPE = "contractNumberType";
  public static final String CIRCUMSTANCES = "circumstances";
  public static final String COUNTRY_OF_RESIDENCE = "countryOfResidence";
  public static final String CLAIM_TYPE_CODE = "claimTypeCode";
  public static final String APPLICATION_CHANNEL = "applicationChannel";
  public static final String PRODUCT_PACKAGE_ID = "productPackageId";
  public static final String SUB_COVERAGE_TYPE_CODE = "subCoverageTypeCode";
  public static final String EVENT_CODE = "event.eventCode";
  public static final String EVENT_DATE = "event.eventDate";
  public static final String EVENT_LOCATION = "event.location";
  public static final String COUNTRY_CODE = "event.location.countryCode";
  public static final String CITY = "event.location.city";
  public static final String INVOLVED_PERSONS = "involvedPersons";
  public static final String INVOLVED_PERSON_ROLES = "involvedPersons[%d].roles";
  public static final String INVOLVED_PERSON_ROLE = "involvedPersons[%d].roles[%d]";
  public static final String INVOLVED_PERSON_ID = "involvedPersons[%d].personId";
  public static final String INVOLVED_PERSON_RELATIONSHIP = "involvedPersons[%d].relationship";
  public static final String TRIP = "trip";
  public static final String PAYMENT_METHOD = "trip.paymentMethod";
  public static final String FORM = "form";
  public static final String FORM_TRIP = "form.trip";
  public static final String FORM_FRAUD_CONSENT = "form.fraudConsent";
  public static final String FORM_NON_USED_TICKET_CONSENT = "form.nonUsedTicketConsent";
  public static final String FORM_CLAIM_AMOUNT_AMOUNT = "form.claimedAmount.amount";
  public static final String PROVIDED = "automationConsent.provided";
  public static final String CONSENT_DATE = "automationConsent.consentDate";
  public static final String INSURED_LUGGAGE_ITEM_OWNER = "form.insuredLuggage[%d].itemOwner";
  public static final String TRAVELERS_PERSON_ID = "form.trip.travelers[%d].personId";
  public static final String TRAVELERS_TRIP_SEGMENT_ID =
      "form.trip.travelers[%d].tickets[%d].tripSegmentId";
}
