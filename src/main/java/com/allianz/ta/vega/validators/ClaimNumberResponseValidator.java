package com.allianz.ta.vega.validators;

import static com.allianz.ta.vega.data.constants.ContractNumberType.EXT;
import static com.allianz.ta.vega.data.constants.ContractNumberType.INT;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.allianz.ta.vega.data.constants.Roles;
import com.allianz.ta.vega.models.abs.AssistanceCases;
import com.allianz.ta.vega.models.abs.AssistanceCasesExtEntity;
import com.allianz.ta.vega.models.abs.Claim;
import com.allianz.ta.vega.models.abs.Contract;
import com.allianz.ta.vega.models.abs.ContractExtEntity;
import com.allianz.ta.vega.models.abs.TailoredObject;
import com.allianz.ta.vega.models.claims.get.claimNumber.response.GetClaimsClaimNumberResponse;
import com.allianz.ta.vega.models.claims.get.claimNumber.response.InvolvedPerson;
import com.allianz.ta.vega.models.claims.post.request.InvolvedPersonRequest;
import com.allianz.ta.vega.models.claims.post.request.PostClaimRequestModel;
import com.allianz.utils.JsonUtils;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.assertj.core.api.SoftAssertions;

public class ClaimNumberResponseValidator {
  private final SoftAssertions softAssertions = new SoftAssertions();
  private final PostClaimRequestModel postClaimRequest;
  private final Claim absClaim;
  private final GetClaimsClaimNumberResponse claimNumberResponse;

  public ClaimNumberResponseValidator(
      String requestJson, Claim absClaim, GetClaimsClaimNumberResponse claimNumberResponse) {
    this.postClaimRequest = JsonUtils.deserialize(requestJson, PostClaimRequestModel.class);
    this.absClaim = absClaim;
    this.claimNumberResponse = claimNumberResponse;
  }

  public void verifyClaim() {
    this.verifyContract()
        .verifyClaimTypeCode()
        .verifySubCoverageTypeCode()
        .verifyClaimSettlementType()
        .verifyClaimCreationDate()
        .verifyCircumstances()
        .verifyClaimedAmount()
        .verifyTrip()
        .verifyInvolvedPersons()
        .verifyEvent()
        .verifyApplicationChannel()
        .verifyRecourseInfo()
        .verifyProductPackage()
        .verifyAutomationAssessment()
        .verifyAdditionalInsurance()
        .verifyAutomationConsent()
        .verifyInvolvedPartiesCounts()
        .assertAll();
  }

  public ClaimNumberResponseValidator verifyContract() {
    assertThat(claimNumberResponse.getContract())
        .as("contract in response must not be null")
        .isNotNull();
    if (postClaimRequest.getContractNumberType() != null) {
      if (INT.name().equals(postClaimRequest.getContractNumberType())) {
        softAssertions
            .assertThat(claimNumberResponse.getContract().getIntContractNumber())
            .as("intContractNumber must match request")
            .isEqualTo(postClaimRequest.getContractNumber());
      } else if (EXT.name().equals(postClaimRequest.getContractNumberType())) {
        softAssertions
            .assertThat(claimNumberResponse.getContract().getExtContractNumber())
            .as("extContractNumber must match request")
            .isEqualTo(postClaimRequest.getContractNumber());
      }
    }
    softAssertions
        .assertThat(claimNumberResponse.getContract().getMasterContractNumber())
        .as("masterContractNumber must be null or non-blank")
        .matches(value -> value == null || !value.isBlank());
    return this;
  }

  public ClaimNumberResponseValidator verifyClaimTypeCode() {
    assertThat(claimNumberResponse.getClaimType())
        .as("claimType in response must not be null")
        .isNotNull();
    softAssertions
        .assertThat(claimNumberResponse.getClaimType().claimTypeCode)
        .as("claimTypeCode should match the value from request")
        .isEqualTo(postClaimRequest.getClaimTypeCode());
    return this;
  }

  public ClaimNumberResponseValidator verifyAutomationConsent() {
    if (claimNumberResponse.getAutomationConsent() == null) {
      return this;
    }
    softAssertions
        .assertThat(claimNumberResponse.getAutomationConsent().isProvided())
        .isEqualTo(postClaimRequest.getAutomationConsent().isProvided());
    softAssertions
        .assertThat(claimNumberResponse.getAutomationConsent().getConsentDate())
        .isEqualTo(postClaimRequest.getAutomationConsent().getConsentDate());
    return this;
  }

  public ClaimNumberResponseValidator verifySubCoverageTypeCode() {
    if (postClaimRequest.getSubCoverageTypeCode() == null) {
      softAssertions
          .assertThat(claimNumberResponse.getSubCoverageTypeCode())
          .as("subCoverageTypeCode must be null when not present in request")
          .isNull();
    } else {
      softAssertions
          .assertThat(claimNumberResponse.getSubCoverageTypeCode())
          .as("subCoverageTypeCode should match request")
          .isEqualTo(postClaimRequest.getSubCoverageTypeCode());
    }
    return this;
  }

  public ClaimNumberResponseValidator verifyClaimSettlementType() {
    if (absClaim.getExtEntity().getClaimSettlementType() != null) {
      softAssertions
          .assertThat(claimNumberResponse.getClaimSettlementType())
          .as("claimSettlementType should match the value from ABS request")
          .isEqualTo(absClaim.getExtEntity().getClaimSettlementType());
    } else {
      softAssertions
          .assertThat(claimNumberResponse.getClaimSettlementType())
          .as("claimSettlementType must be null or empty when ABS value is not provided")
          .isIn(null, "");
    }
    return this;
  }

  public ClaimNumberResponseValidator verifyClaimCreationDate() {
    assertThat(claimNumberResponse.getClaimCreationDate())
        .as("claimCreationDate must not be null in response")
        .isNotNull();
    softAssertions
        .assertThat(claimNumberResponse.getClaimCreationDate())
        .as("claimCreationDate should be today")
        .isEqualTo(LocalDate.now().toString());
    return this;
  }

  public ClaimNumberResponseValidator verifyCircumstances() {
    softAssertions
        .assertThat(claimNumberResponse.getCircumstances())
        .as("circumstances should match request")
        .isEqualTo(postClaimRequest.getCircumstances());
    return this;
  }

  public ClaimNumberResponseValidator verifyClaimedAmount() {
    if (claimNumberResponse.getClaimedAmount() == null) {
      return this;
    }
    softAssertions
        .assertThat(claimNumberResponse.getClaimedAmount().getAmount())
        .as("claimedAmount.amount should match request")
        .isEqualTo(postClaimRequest.getForm().getClaimedAmount().getAmount());
    softAssertions
        .assertThat(claimNumberResponse.getClaimedAmount().getCurrency())
        .as("claimedAmount.currency should match request")
        .isEqualTo(postClaimRequest.getForm().getClaimedAmount().getCurrency());
    return this;
  }

  public ClaimNumberResponseValidator verifyTrip() {
    assertThat(claimNumberResponse.getTrip())
        .as("trip must not be null in the response")
        .isNotNull();
    if (postClaimRequest.getTrip().getPaymentMethod() != null) {
      softAssertions
          .assertThat(claimNumberResponse.getTrip().getPaymentMethod())
          .as("trip.paymentMethod should match request")
          .isEqualTo(postClaimRequest.getTrip().getPaymentMethod());
    }
    if (postClaimRequest.getForm().getTrip().getDestinationCountry() != null) {
      softAssertions
          .assertThat(claimNumberResponse.getTrip().getDestinationCountry())
          .as("trip.destinationCountry should match request")
          .isEqualTo(postClaimRequest.getForm().getTrip().getDestinationCountry());
    }
    if (postClaimRequest.getForm().getTrip().getBookingDate() != null) {
      softAssertions
          .assertThat(claimNumberResponse.getTrip().getBookingDate())
          .as("trip.bookingDate should match request")
          .isEqualTo(postClaimRequest.getForm().getTrip().getBookingDate());
    }
    if (postClaimRequest.getForm().getTrip().getReturnDate() != null) {
      softAssertions
          .assertThat(claimNumberResponse.getTrip().getReturnDate())
          .as("trip.returnDate should match request")
          .isEqualTo(postClaimRequest.getForm().getTrip().getReturnDate());
    }
    if (postClaimRequest.getForm().getTrip().getLuggageDeliveryActualDate() != null) {
      softAssertions
          .assertThat(claimNumberResponse.getTrip().getLuggageDeliveryActualDate())
          .as("trip.luggageDeliveryActualDate should match request")
          .isEqualTo(postClaimRequest.getForm().getTrip().getLuggageDeliveryActualDate());
    }
    if (postClaimRequest.getForm().getTrip().getPrice() != null
        && claimNumberResponse.getTrip().getPrice() != null) {
      softAssertions
          .assertThat(claimNumberResponse.getTrip().getPrice().getAmount())
          .as("trip.price.amount should match request")
          .isEqualTo(postClaimRequest.getForm().getTrip().getPrice().getAmount());
      softAssertions
          .assertThat(claimNumberResponse.getTrip().getPrice().getCurrency())
          .as("trip.price.currency should match request")
          .isEqualTo(postClaimRequest.getForm().getTrip().getPrice().getCurrency());
    }
    return this;
  }

  /**
   * Verifies involved persons by comparing only the persons that were sent in the request (see
   * {@link InvolvedPersonRequest()}). ABS may return additional persons or extra fields that are
   * not part of the request, so they are ignored. According to the specification, only personId,
   * relationship and roles are required, so only these fields are verified.
   *
   * @return this validator
   */
  public ClaimNumberResponseValidator verifyInvolvedPersons() {
    List<InvolvedPerson> actualInvolvedPersons =
        Optional.ofNullable(claimNumberResponse.getInvolvedPersons())
            .orElse(Collections.emptyList());
    List<InvolvedPersonRequest> requestInvolvedPersons =
        Optional.ofNullable(postClaimRequest.getInvolvedPersons()).orElse(Collections.emptyList());
    List<InvolvedPerson> expectedInvolvedPersons =
        requestInvolvedPersons.stream()
            .map(
                requestPerson -> {
                  InvolvedPerson expectedPerson = new InvolvedPerson();
                  expectedPerson.setPersonId(requestPerson.getPersonId());
                  expectedPerson.setRelationship(requestPerson.getRelationship());
                  expectedPerson.setRoles(extractRolesFromAbs(requestPerson.getPersonId()));
                  return expectedPerson;
                })
            .collect(Collectors.toList());
    List<InvolvedPerson> actualFilteredInvolvedPersons =
        requestInvolvedPersons.stream()
            .map(
                requestPerson ->
                    actualInvolvedPersons.stream()
                        .filter(
                            actualPerson ->
                                requestPerson.getPersonId().equals(actualPerson.getPersonId()))
                        .findFirst()
                        .orElseThrow(
                            () ->
                                new AssertionError(
                                    "Person with personId="
                                        + requestPerson.getPersonId()
                                        + " not found in response")))
            .collect(Collectors.toList());
    assertThat(actualFilteredInvolvedPersons)
        .usingRecursiveComparison()
        .comparingOnlyFields("personId", "relationship", "roles")
        .ignoringCollectionOrder()
        .isEqualTo(expectedInvolvedPersons);
    return this;
  }

  private List<String> extractRolesFromAbs(String personId) {
    return Optional.ofNullable(absClaim.getParties()).orElse(Collections.emptyList()).stream()
        .filter(p -> personId.equals(p.self))
        .flatMap(p -> p.roles != null ? p.roles.stream() : Stream.empty())
        .flatMap(r -> r.claimRole != null ? r.claimRole.stream() : Stream.empty())
        .map(Roles::fromAbsValue)
        .filter(Objects::nonNull)
        .map(Enum::name)
        .collect(Collectors.toList());
  }

  public ClaimNumberResponseValidator verifyAdditionalInsurance() {
    if (postClaimRequest.getAdditionalInsurance() != null) {
      assertThat(claimNumberResponse.getAdditionalInsurance())
          .as("additionalInsurance must not be null when sent in request")
          .isNotNull();
      softAssertions
          .assertThat(claimNumberResponse.getAdditionalInsurance().getExistent())
          .as("additionalInsurance.existent must match request")
          .isEqualTo(postClaimRequest.getAdditionalInsurance().getExistent());
      softAssertions
          .assertThat(claimNumberResponse.getAdditionalInsurance().getDescription())
          .as("additionalInsurance.description must match request")
          .isEqualTo(postClaimRequest.getAdditionalInsurance().getDescription());
    }
    return this;
  }

  public ClaimNumberResponseValidator verifyEvent() {
    assertThat(claimNumberResponse.getEvent()).as("event must not be null in response").isNotNull();
    softAssertions
        .assertThat(claimNumberResponse.getEvent().getEventCode())
        .as("event.eventCode should match request")
        .isEqualTo(postClaimRequest.getEvent().getEventCode());
    softAssertions
        .assertThat(claimNumberResponse.getEvent().getEventDate())
        .as("event.eventDate should match request")
        .isEqualTo(postClaimRequest.getEvent().getEventDate());
    assertThat(claimNumberResponse.getEvent().getLocation())
        .as("event.location must not be null in response")
        .isNotNull();
    String expectedCity = postClaimRequest.getEvent().getLocation().getCity();
    if (expectedCity == null || expectedCity.isEmpty()) {
      expectedCity = null;
    }
    softAssertions
        .assertThat(claimNumberResponse.getEvent().getLocation().getCity())
        .as("event.location.city should match request (empty string or null returns as null)")
        .isEqualTo(expectedCity);
    softAssertions
        .assertThat(claimNumberResponse.getEvent().getLocation().getCountryCode())
        .as("event.location.countryCode should match request")
        .isEqualTo(postClaimRequest.getEvent().getLocation().getCountryCode());
    return this;
  }

  public ClaimNumberResponseValidator verifyApplicationChannel() {
    softAssertions
        .assertThat(claimNumberResponse.getApplicationChannel())
        .as("applicationChannel should match request")
        .isEqualTo(postClaimRequest.getApplicationChannel());
    return this;
  }

  public ClaimNumberResponseValidator verifyProductPackage() {
    assertThat(claimNumberResponse.getProductPackage())
        .as("productPackage must not be null in response")
        .isNotNull();
    String expectedId =
        Optional.ofNullable(absClaim.getExtEntity().getProductPackage())
            .map(pp -> pp.self)
            .orElse("");
    String expectedName =
        Optional.ofNullable(absClaim.getExtEntity().getProductPackage())
            .map(pp -> pp.productPackageName)
            .orElse("");
    softAssertions
        .assertThat(claimNumberResponse.getProductPackage().getId())
        .as("productPackage.id should match ABS or be empty")
        .isEqualTo(expectedId);
    softAssertions
        .assertThat(claimNumberResponse.getProductPackage().getName())
        .as("productPackage.name should match ABS or be empty")
        .isEqualTo(expectedName);
    return this;
  }

  public ClaimNumberResponseValidator verifyRecourseInfo() {
    if (claimNumberResponse.getRecourseInfo() == null) {
      return this;
    }
    String expected = absClaim.getRecourseInfo();
    if (expected != null && expected.isEmpty()) {
      expected = null;
    }
    softAssertions
        .assertThat(claimNumberResponse.getRecourseInfo())
        .as("recourseInfo should match ABS or be null")
        .isEqualTo(expected);
    return this;
  }

  public ClaimNumberResponseValidator verifyInvolvedPartiesCounts() {
    assertThat(claimNumberResponse.getInvolvedPartiesCounts())
        .as("involvedPartiesCount must not be null in response")
        .isNotNull();
    String expectedNumberOfInvolvedPersons =
        Optional.ofNullable(absClaim.getAssistanceCases()).stream()
            .flatMap(List::stream)
            .findFirst()
            .map(AssistanceCases::getExtEntity)
            .map(AssistanceCasesExtEntity::getNumberOfInvolvedParties)
            .filter(value -> !value.isEmpty())
            .orElse(null);
    String expectedNumberOfInvolvedChildren =
        Optional.ofNullable(absClaim.getContract())
            .map(Contract::getExtEntity)
            .map(ContractExtEntity::getTailoredObjects)
            .filter(list -> !list.isEmpty())
            .map(List::getFirst)
            .map(TailoredObject::getValue)
            .filter(value -> !value.isEmpty())
            .orElse(null);
    softAssertions
        .assertThat(claimNumberResponse.getInvolvedPartiesCounts().getNumberOfInvolvedPersons())
        .as("numberOfInvolvedPersons should match ABS or be null")
        .isEqualTo(expectedNumberOfInvolvedPersons);
    softAssertions
        .assertThat(claimNumberResponse.getInvolvedPartiesCounts().getNumberOfInvolvedChildren())
        .as("numberOfInvolvedChildren should match ABS or be null")
        .isEqualTo(expectedNumberOfInvolvedChildren);
    return this;
  }

  public ClaimNumberResponseValidator verifyAutomationAssessment() {
    assertThat(claimNumberResponse.getAutomationAssessment())
        .as("automationAssessment must not be null in response")
        .isNotNull();
    String expectedStatus =
        Optional.ofNullable(absClaim.getExtEntity().getAssessmentDetails())
            .filter(list -> !list.isEmpty())
            .map(list -> list.get(0).getExternalSystemStatus())
            .filter(s -> !s.isBlank())
            .orElse(null);
    String expectedFeedback =
        Optional.ofNullable(absClaim.getExtEntity().getAssessmentDetails())
            .filter(list -> !list.isEmpty())
            .map(list -> list.get(0).getExternalSystemFeedback())
            .filter(s -> !s.isBlank())
            .orElse(null);
    String expectedAssessmentDetailId =
        Optional.ofNullable(absClaim.getExtEntity().getAssessmentDetails())
            .filter(list -> !list.isEmpty())
            .map(list -> list.get(0).getSelf())
            .filter(s -> !s.isBlank())
            .orElse(null);
    softAssertions
        .assertThat(claimNumberResponse.getAutomationAssessment().getStatus())
        .as("automationAssessment.status must match ABS value")
        .isEqualTo(expectedStatus);
    softAssertions
        .assertThat(claimNumberResponse.getAutomationAssessment().getFeedback())
        .as("automationAssessment.feedback must match ABS value")
        .isEqualTo(expectedFeedback);
    softAssertions
        .assertThat(claimNumberResponse.getAutomationAssessment().getAssessmentDetailId())
        .as("automationAssessment.assessmentDetailId must match ABS value")
        .isEqualTo(expectedAssessmentDetailId);
    return this;
  }

  public void assertAll() {
    softAssertions.assertAll();
  }
}
