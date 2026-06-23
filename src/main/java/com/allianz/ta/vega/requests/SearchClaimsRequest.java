package com.allianz.ta.vega.requests;

import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.BANK_ACCOUNT_STATUS;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.BIC;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.BIRTH_DATE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.BOOKING_TYPES;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.BP_CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.CITY;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.CLAIM_STATUS_CODES;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.CONTRACT_NUMBER_TYPE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.COUNTRY_CODE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.EMAIL;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.EVENT_CODE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.FIRST_NAME;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.IBAN;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.LAST_NAME;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.LOCAL_ACCOUNT_NUMBER;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.LOCAL_BANK_CODE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.PAYMENT_STATUSES;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.PERIOD_IN_MONTHS;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.PHONE_NUMBER;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.POST_CODE;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.STREET;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.STREET_NUMBER;
import static com.allianz.ta.vega.data.constants.PostSearchClaimsParameters.TENANT;
import static com.allianz.ta.vega.requests.TravelClaimsBaseRequest.Endpoints.SEARCH_CLAIMS;
import static io.restassured.RestAssured.given;

import com.allianz.requests.requestbuilders.RequestBuilder;
import com.allianz.ta.vega.verifications.SearchClaimsVerification;
import com.allianz.utils.JsonUtils;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode(callSuper = true)
public class SearchClaimsRequest extends TravelClaimsBaseRequest {
  SearchClaimsRequest() {
    super();
  }

  private SearchClaimsVerification postSearchClaims(String requestBody, ContentType contentType) {
    Response response =
        given()
            .spec(requestSpecification)
            .contentType(contentType)
            .body(requestBody)
            .post(SEARCH_CLAIMS);
    return new SearchClaimsVerification(response);
  }

  public SearchClaimsBuilder builder() {
    return new SearchClaimsBuilder();
  }

  public class SearchClaimsBuilder extends RequestBuilder {

    private String body;
    private ContentType contentType = ContentType.JSON;

    public SearchClaimsBuilder body(String body) {
      this.body = body;
      return this;
    }

    public SearchClaimsBuilder contentType(ContentType contentType) {
      this.contentType = contentType;
      return this;
    }

    public SearchClaimsBuilder contractNumber(String contractNumber) {
      addBodyParameter(CONTRACT_NUMBER, contractNumber);
      return this;
    }

    public SearchClaimsBuilder bpContractNumber(String bpContractNumber) {
      addBodyParameter(BP_CONTRACT_NUMBER, bpContractNumber);
      return this;
    }

    public SearchClaimsBuilder contractNumberType(String contractNumberType) {
      addBodyParameter(CONTRACT_NUMBER_TYPE, contractNumberType);
      return this;
    }

    public SearchClaimsBuilder firstName(String firstName) {
      addBodyParameter(FIRST_NAME, firstName);
      return this;
    }

    public SearchClaimsBuilder lastName(String lastName) {
      addBodyParameter(LAST_NAME, lastName);
      return this;
    }

    public SearchClaimsBuilder birthDate(String birthDate) {
      addBodyParameter(BIRTH_DATE, birthDate);
      return this;
    }

    public SearchClaimsBuilder periodInMonths(String periodInMonths) {
      addBodyParameter(PERIOD_IN_MONTHS, periodInMonths);
      return this;
    }

    public SearchClaimsBuilder tenant(String tenant) {
      addBodyParameter(TENANT, tenant);
      return this;
    }

    public SearchClaimsBuilder email(String email) {
      addBodyParameter(EMAIL, email);
      return this;
    }

    public SearchClaimsBuilder phoneNumber(String phoneNumber) {
      addBodyParameter(PHONE_NUMBER, phoneNumber);
      return this;
    }

    public SearchClaimsBuilder countryCode(String countryCode) {
      addBodyParameter(COUNTRY_CODE, countryCode);
      return this;
    }

    public SearchClaimsBuilder postCode(String postCode) {
      addBodyParameter(POST_CODE, postCode);
      return this;
    }

    public SearchClaimsBuilder city(String city) {
      addBodyParameter(CITY, city);
      return this;
    }

    public SearchClaimsBuilder street(String street) {
      addBodyParameter(STREET, street);
      return this;
    }

    public SearchClaimsBuilder streetNumber(String streetNumber) {
      addBodyParameter(STREET_NUMBER, streetNumber);
      return this;
    }

    public SearchClaimsBuilder iban(String iban) {
      addBodyParameter(IBAN, iban);
      return this;
    }

    public SearchClaimsBuilder bic(String bic) {
      addBodyParameter(BIC, bic);
      return this;
    }

    public SearchClaimsBuilder localAccountNumber(String localAccountNumber) {
      addBodyParameter(LOCAL_ACCOUNT_NUMBER, localAccountNumber);
      return this;
    }

    public SearchClaimsBuilder localBankCode(String localBankCode) {
      addBodyParameter(LOCAL_BANK_CODE, localBankCode);
      return this;
    }

    public SearchClaimsBuilder bankAccountStatus(String bankAccountStatus) {
      addBodyParameter(BANK_ACCOUNT_STATUS, bankAccountStatus);
      return this;
    }

    public SearchClaimsBuilder eventCode(String eventCode) {
      addBodyParameter(EVENT_CODE, eventCode);
      return this;
    }

    public SearchClaimsBuilder paymentStatuses(String[] paymentStatuses) {
      addBodyParameter(PAYMENT_STATUSES, paymentStatuses);
      return this;
    }

    public SearchClaimsBuilder bookingTypes(String[] bookingTypes) {
      addBodyParameter(BOOKING_TYPES, bookingTypes);
      return this;
    }

    public SearchClaimsBuilder claimStatusCodes(String[] claimStatusCodes) {
      addBodyParameter(CLAIM_STATUS_CODES, claimStatusCodes);
      return this;
    }

    @Override
    public SearchClaimsVerification performRequest() {
      String requestBody =
          getBodyParameters().isEmpty() ? body : JsonUtils.serialize(getBodyParameters());
      return postSearchClaims(requestBody, contentType);
    }
  }
}
