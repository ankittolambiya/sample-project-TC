package com.allianz.ta.vega.models.claims.get.claimNumber.response;

import lombok.Data;

@Data
public class Trip {
  public String returnDate;
  public Price price;
  public RebookingFee rebookingFee;
  public String paymentMethod;
  public String bookingDate;
  public String departureDate;
  public String destinationCountry;
  public String luggageDeliveryActualDate;
  public DelayPeriod delayPeriod;
  public String cancellationDate;
  public CancellationFee cancellationFee;
  public Integer numberOfCancelledTickets;
}
