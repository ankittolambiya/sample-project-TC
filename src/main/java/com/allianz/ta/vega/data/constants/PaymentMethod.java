package com.allianz.ta.vega.data.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum PaymentMethod {
  AMERICAN_EXPRESS("AmericanExpress"),
  MASTERCARD("Mastercard"),
  VISA("Visa"),
  DEBIT_CARD("DebitCard"),
  CASH("Cash"),
  PAY_PAL("PayPal"),
  OTHER("Other");

  private String value;

  @Override
  public String toString() {
    return this.value;
  }
}
