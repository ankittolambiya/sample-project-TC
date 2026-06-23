package com.allianz.ta.vega.utils.converters;

import static com.allianz.ta.vega.utils.converters.ClaimStatusMapper.mapClaimStatus;
import static java.util.stream.Collectors.toList;

import com.allianz.exceptions.ResponseProcessingException;
import com.allianz.ta.abs.model.datalist.ABSDataListResponseModel;
import com.allianz.ta.abs.model.datalist.Option;
import com.allianz.ta.vega.models.abs.ClaimInfo;
import com.allianz.ta.vega.models.claims.get.contractNumber.response.ClaimStatus;
import com.allianz.ta.vega.models.claims.get.contractNumber.response.ClaimType;
import com.allianz.ta.vega.models.claims.get.contractNumber.response.Event;
import com.allianz.ta.vega.models.claims.get.contractNumber.response.GetClaimsContractNumberResponseModel;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ClaimInfosConverter {

  public List<GetClaimsContractNumberResponseModel> convertClaimInfosToClaimsResponse(
      List<ClaimInfo> claimInfos, String contractNumber, ABSDataListResponseModel dataList) {

    return claimInfos.stream()
        .map(
            claimInfo ->
                new GetClaimsContractNumberResponseModel()
                    .withAzClaimNumber(claimInfo.claimNumber)
                    .withContractNumber(contractNumber)
                    .withClaimType(createClaimType(claimInfo, dataList))
                    .withClaimStatus(createClaimStatus(claimInfo))
                    .withEvent(createEvent(claimInfo))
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
    return new Event(localDate.toString());
  }

  private String createClosingDate(ClaimInfo claimInfo) {
    OffsetDateTime closingTime = OffsetDateTime.parse(claimInfo.closingDateTime);
    OffsetDateTime creationTime = OffsetDateTime.parse(claimInfo.claim.getCreationDateTime());
    return closingTime.isAfter(creationTime) ? closingTime.toLocalDate().toString() : null;
  }
}
