package com.allianz.ta.vega.utils.converters;

import static com.allianz.ta.vega.utils.converters.ClaimStatusMapper.mapClaimStatus;
import static java.util.stream.Collectors.toList;

import com.allianz.exceptions.ResponseProcessingException;
import com.allianz.ta.abs.model.datalist.ABSDataListResponseModel;
import com.allianz.ta.abs.model.datalist.Option;
import com.allianz.ta.vega.models.abs.AbsPaymentTransactions;
import com.allianz.ta.vega.models.abs.ClaimInfo;
import com.allianz.ta.vega.models.claims.search.response.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClaimInfosSearchConverter {
  public List<SearchClaimsResponseModel> convertClaimInfosToClaimsResponse(
      List<ClaimInfo> claimInfos, String contractNumber, ABSDataListResponseModel dataList) {

    return claimInfos.stream()
        .map(
            claimInfo ->
                new SearchClaimsResponseModel()
                    .withAzClaimNumber(claimInfo.claimNumber)
                    .withContractNumber(contractNumber)
                    .withClaimType(createClaimType(claimInfo, dataList))
                    .withClaimStatus(createClaimStatus(claimInfo))
                    .withEvent(createEvent(claimInfo))
                    .withPaymentTransactions(createPaymentTransactions(claimInfo))
                    .withClaimCreationDate(
                        OffsetDateTime.parse(claimInfo.claim.getCreationDateTime())
                            .toLocalDate()
                            .toString())
                    .withClaimClosingDate(createClosingDate(claimInfo)))
        .collect(toList());
  }

  private ClaimType createClaimType(ClaimInfo claimInfo, ABSDataListResponseModel dataList) {
    Option matchedOption =
        dataList.options.stream()
            .filter(option -> option.value.equals(claimInfo.classProduct))
            .findFirst()
            .orElseThrow(
                () ->
                    new ResponseProcessingException(
                        "Can't find datalist option with classProduct: " + claimInfo.classProduct));
    return new ClaimType(claimInfo.classProduct, matchedOption.label);
  }

  private ClaimStatus createClaimStatus(ClaimInfo claimInfo) {
    ClaimStatusMapper.Status status = mapClaimStatus(claimInfo);
    return new ClaimStatus(status.code, status.description, claimInfo.notificationDate);
  }

  private Event createEvent(ClaimInfo claimInfo) {
    LocalDate localDate =
        LocalDate.parse(claimInfo.lossDateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    return new Event(claimInfo.lossType, localDate.toString());
  }

  private List<PaymentTransactions> createPaymentTransactions(ClaimInfo claimInfo) {
    if (claimInfo.claim == null
        || claimInfo.claim.getExtEntity() == null
        || claimInfo.claim.getExtEntity().paymentTransactions == null) {
      return Collections.emptyList();
    }

    AbsPaymentTransactions[] absPaymentTransactions =
        claimInfo.claim.getExtEntity().paymentTransactions;
    List<PaymentTransactions> paymentTransactions = new ArrayList<>();
    for (AbsPaymentTransactions absPaymentTransaction : absPaymentTransactions) {
      paymentTransactions.add(
          new PaymentTransactions(
              absPaymentTransaction.accountingDate,
              createPaymentTransactionAmount(absPaymentTransaction),
              absPaymentTransaction.amountType,
              absPaymentTransaction.bookingType,
              absPaymentTransaction.paidDate,
              absPaymentTransaction.paymentStatus));
    }
    return paymentTransactions;
  }

  private static PaymentTransactionAmount createPaymentTransactionAmount(
      AbsPaymentTransactions absPaymentTransaction) {
    String absAmount = absPaymentTransaction.amount;
    String[] absAmountSplit = absAmount.split(" ");
    String currency = absAmountSplit[0];
    double amount;
    try {
      amount = Double.parseDouble(absAmountSplit[1]);
    } catch (NumberFormatException e) {
      throw new ResponseProcessingException(
          "Can not parse amount into double: " + absAmountSplit[1]);
    }
    return new PaymentTransactionAmount(amount, currency);
  }

  private String createClosingDate(ClaimInfo claimInfo) {
    OffsetDateTime closingTime = OffsetDateTime.parse(claimInfo.closingDateTime);
    OffsetDateTime creationTime = OffsetDateTime.parse(claimInfo.claim.getCreationDateTime());
    return closingTime.isAfter(creationTime) ? closingTime.toLocalDate().toString() : null;
  }
}
