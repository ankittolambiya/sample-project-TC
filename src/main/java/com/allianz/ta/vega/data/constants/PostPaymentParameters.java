package com.allianz.ta.vega.data.constants;

public class PostPaymentParameters {
  public static final String AZ_CLAIM_NUMBER = "azClaimNumber";
  public static final String AUTOMATIC_PAYMENT = "automaticPayment";
  public static final String EMAIL = "email";
  public static final String INVOICE = "invoice";
  public static final String SUB_COVERAGE_SEQUENCE_NUMBER = "invoice.subCoverageSequenceNumber";
  public static final String BENEFIT_CODE = "invoice.benefitCode";
  public static final String RECEIPT_DATE_TIME = "invoice.receiptDateTime";
  public static final String ISSUING_DATE_TIME = "invoice.issuingDateTime";
  public static final String PAYMENT_DATA = "invoice.paymentData";
  public static final String ID = "invoice.paymentData.id";
  public static final String CLAIMED_AMOUNT = "invoice.paymentData.claimedAmount";
  public static final String FINAL_AMOUNT = "invoice.paymentData.finalAmount";
  public static final String CURRENCY = "invoice.paymentData.currency";
  public static final String DEDUCTIBLES = "invoice.paymentData.deductibles";
  public static final String DEDUCTIBLE_TEXT = "invoice.paymentData.deductibles[%d].text";
  public static final String DEDUCTIBLE_AMOUNT = "invoice.paymentData.deductibles[%d].amount";
  public static final String COSTS = "invoice.paymentData.costs";
  public static final String COST_TEXT = "invoice.paymentData.costs[%d].text";
  public static final String COST_AMOUNT = "invoice.paymentData.costs[%d].amount";
  public static final String COMMENTS = "comments";
  public static final String CATEGORY = "comments[%d].category";
  public static final String COMMENT = "comments[%d].comment";
}
