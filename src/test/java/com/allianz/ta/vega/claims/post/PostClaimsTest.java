package com.allianz.ta.vega.claims.post;

import static com.allianz.ta.vega.data.DocumentProvider.getRandomDoc;
import static com.allianz.ta.vega.data.PostClaimsData.OPEN_POLICY_INT_CONTRACT;
import static com.allianz.ta.vega.data.PostClaimsData.PERSON_UNINSURED_UNDER_CONTRACT;
import static com.allianz.ta.vega.data.PostClaimsData.getRequestBodyFraudNonUserTicketConsents;
import static com.allianz.ta.vega.data.PostClaimsData.getRequestBodyMultipleObjects;
import static com.allianz.ta.vega.data.PostDraftDocUploadLinkData.generateDraftDocUploadLinkRequest;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICF;
import static com.allianz.ta.vega.data.constants.ContractCategory.OP;
import static com.allianz.ta.vega.data.constants.ContractNumberType.INT;
import static com.allianz.ta.vega.data.constants.DefaultClaimStatuses.COMPLETE_WITHOUT_DOCUMENTS;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.APPLICATION_CHANNEL;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.CITY;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INVOLVED_PERSON_ID;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INVOLVED_PERSON_RELATIONSHIP;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INVOLVED_PERSON_ROLE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.PAYMENT_METHOD;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.SUB_COVERAGE_TYPE_CODE;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.data.constants.DocumentSample;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkRequestModel;
import com.allianz.ta.vega.models.draftdoc.uploadlink.DraftDocUploadLinkResponseModel;
import com.allianz.ta.vega.requests.DocumentsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsApiProvider;
import com.allianz.ta.vega.requests.TravelClaimsClaimsRequest;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.JsonUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PostClaimsTest {

  private final ThreadLocal<TCCSteps> tccSteps = new ThreadLocal<>();

  private final ContractCategory contractCategory = OP;

  private final TravelClaimsClaimsRequest api = new TravelClaimsApiProvider().getClaimsRequest();

  @BeforeMethod(groups = "SMOKE")
  public void setup() {
    tccSteps.set(new TCCSteps());
  }

  @Test(description = "POST claims with all parameters and max length", groups = "SMOKE")
  public void createClaimWithAllParametersAndMaxLengthTest() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody,
            Map.of("contractNumber", OPEN_POLICY_INT_CONTRACT, "contractNumberType", INT.name()));

    String claimNumber =
        api.postClaims(modifiedBody)
            .checkClaimIsCreated()
            .checkHeaderLocationExist()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(modifiedBody);
  }

  @Test(description = "POST claims by INT contract number")
  public void createClaimByIntContractTest() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);

    tccSteps.get().prepareDataInDB(requestBody);

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkHeaderLocationExist()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(requestBody);
  }

  @Test(description = "POST claims with only required parameters")
  public void createClaimWithOnlyRequiredParametersTest() {
    String requestBody = PostClaimsData.getRequestBodyOnlyRequiredFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkHeaderLocationExist()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(requestBody);
  }

  @Test(description = "POST claims with empty city")
  public void createClaimWithEmptyCity() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);
    String modifiedBody = JsonUtils.changeFieldValueJsonPath(requestBody, CITY, "");

    String claimNumber =
        api.postClaims(modifiedBody)
            .checkClaimIsCreated()
            .checkHeaderLocationExist()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(modifiedBody);
  }

  @Test(
      description = "POST claims with different application channels",
      dataProvider = "getApplicationChannels",
      dataProviderClass = PostClaimsData.class,
      groups = "SMOKE")
  public void createClaimWithApplicationChannelTest(String applicationChannel) {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);

    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, APPLICATION_CHANNEL, applicationChannel);

    String claimNumber =
        api.postClaims(modifiedBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();
    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(modifiedBody);
  }

  @Test(
      description = "POST claims with different payment methods",
      dataProvider = "getAllPaymentMethods",
      dataProviderClass = PostClaimsData.class,
      groups = "SMOKE")
  public void createClaimWithPaymentMethodsTest(String paymentMethod) {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);

    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(requestBody, PAYMENT_METHOD, paymentMethod);

    String claimNumber =
        api.postClaims(modifiedBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();

    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(modifiedBody);
  }

  @Test(
      description = "POST claims with different relationship",
      dataProvider = "getAllRelationship",
      dataProviderClass = PostClaimsData.class,
      groups = "SMOKE")
  public void createClaimWithRelationshipTest(String relationship) {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);

    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, String.format(INVOLVED_PERSON_RELATIONSHIP, 0), relationship);

    String claimNumber =
        api.postClaims(modifiedBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();
    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(modifiedBody);
  }

  @Test(
      description = "POST claim with person doesn't insured under the contract without role 'IN'",
      groups = "SMOKE")
  public void createClaimWithoutValidationPersonNotUnderContractTest() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);

    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody, String.format(INVOLVED_PERSON_ID, 0), PERSON_UNINSURED_UNDER_CONTRACT);
    modifiedBody =
        JsonUtils.removeFieldByJsonPath(modifiedBody, String.format(INVOLVED_PERSON_ROLE, 0, 0));

    String claimNumber =
        api.postClaims(modifiedBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();
    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(modifiedBody);
  }

  @Test(description = "POST claims with draft documents (1 or 2)", groups = "SMOKE")
  public void createClaimWithDraftDocumentsTest() {
    String requestBody = getRequestBodyMultipleObjects(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);
    List<String> draftDocumentIds = new ArrayList<>();

    for (int i = 0; i < new Random().nextInt(2) + 1; i++) {
      DocumentSample document = getRandomDoc();
      DraftDocUploadLinkRequestModel requestModel =
          generateDraftDocUploadLinkRequest(
              tccSteps.get().getTccResponseInformation().getDocumentTemplate(), document);
      DraftDocUploadLinkResponseModel response =
          new TravelClaimsApiProvider()
              .getDraftDocRequest()
              .postDraftDocUploadLink(requestModel)
              .is201WithSuccessScheme()
              .getResponseModel();
      new DocumentsApiProvider()
          .getUploadDocumentRequest()
          .uploadDraftDocByLink(response.getUploadLink(), document)
          .checkResponseCodeIs(200)
          .checkUploadedDraftDocWithWaiter(response.getDraftDocumentId());
      draftDocumentIds.add(response.getDraftDocumentId());
    }

    String modifiedBody =
        JsonUtils.addFieldJsonPath(requestBody, "$.draftDocumentIds", draftDocumentIds);

    String claimNumber =
        api.postClaims(modifiedBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();
    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(modifiedBody);
  }

  @Test(
      description = "POST claims with all parameters to check Data Privacy consent",
      groups = "SMOKE")
  public void createClaimWithAllParametersAndMaxLengthTestForDataPrivacyConsent() {
    String requestBody =
        PostClaimsData.getRequestBodyAllFieldsForDataPrivacyConsent(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);
    String modifiedBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody,
            Map.of("contractNumber", OPEN_POLICY_INT_CONTRACT, "contractNumberType", INT.name()));

    String claimNumber =
        api.postClaims(modifiedBody)
            .checkClaimIsCreated()
            .checkHeaderLocationExist()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();
    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(modifiedBody);
  }

  @Test(description = "POST claims with provided insured luggage")
  public void createClaimWithInsuredLuggageTest() {
    String requestBody = PostClaimsData.getRequestBodyInsuredLuggage(contractCategory);
    tccSteps.get().prepareDataInDB(requestBody);

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkHeaderLocationExist()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();
    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(requestBody);
  }

  @Test(description = "POST claims when claimTypeCode = ET with Fraud and NonUsedTicket consents")
  public void createClaimWithFraudNonUsedTicketConsentsTest() {
    String requestBody = getRequestBodyFraudNonUserTicketConsents();

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();
    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(requestBody);
  }

  @Test(description = "POST claims with ICF contract type")
  public void createClaimICFContractTest() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(ICF);
    requestBody = JsonUtils.removeFieldByJsonPath(requestBody, SUB_COVERAGE_TYPE_CODE);
    tccSteps.get().prepareDataInDB(requestBody);

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();
    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(requestBody);
  }

  @Test(description = "POST claims without subCoverageTypeCode")
  public void createClaimWithoutSubCoverageTypeCode() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    requestBody = JsonUtils.removeFieldByJsonPath(requestBody, SUB_COVERAGE_TYPE_CODE);
    tccSteps.get().prepareDataInDB(requestBody);

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();
    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(requestBody);
  }

  @Test(description = "POST claims when contract has SNCF business unit")
  public void createClaimWithSNCFContractTest() {
    String requestBody = PostClaimsData.getRequestBodySNCF();

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();
    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(requestBody);
  }

  @Test(description = "POST claims when contract has SNCF business unit and claimType RR")
  public void createClaimWithSNCFContractAndRRClaimTypeTest() {
    String requestBody = PostClaimsData.getRequestBodySNCFWithRRClaimType();

    String claimNumber =
        api.postClaims(requestBody)
            .checkClaimIsCreated()
            .checkClaimStatusIs(COMPLETE_WITHOUT_DOCUMENTS)
            .getClaimNumber();
    api.getClaimsByClaimNumber(claimNumber)
        .is200WithSuccessScheme()
        .checkClaimMatchesRequest(requestBody);
  }

  @AfterMethod(groups = "SMOKE", alwaysRun = true)
  public void cleanDB() {
    tccSteps.get().clearDataInDB();
  }
}
