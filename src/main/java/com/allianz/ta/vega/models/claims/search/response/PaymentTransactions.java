package com.allianz.ta.vega.models.claims.search.response;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode
@ToString
@AllArgsConstructor
public class PaymentTransactions {
  public String accountingDate;
  public PaymentTransactionAmount paymentTransactionAmount;
  public String amountType;
  public String bookingType;
  public String paidDate;
  public String paymentStatus;
}
