package com.allianz.ta.vega.models.claims.post.request;

import lombok.Data;

@Data
public class TripForm {
  public String destinationCountry;
  public String cancellationDate;
  public String bookingDate;
  public String returnDate;
  public Price price;
  public String luggageDeliveryActualDate;
}
