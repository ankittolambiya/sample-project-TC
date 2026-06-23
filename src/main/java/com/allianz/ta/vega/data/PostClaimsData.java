package com.allianz.ta.vega.data;

import static com.allianz.constants.ValidationRule.VALIDATION_RULE_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ClaimsValidationRule.VR_MAX_LENGTH;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICF;
import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.ta.vega.data.constants.ContractCategory.OP;
import static com.allianz.ta.vega.data.constants.ContractNumberType.EXT;
import static com.allianz.ta.vega.data.constants.ContractNumberType.INT;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.BP_CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.CIRCUMSTANCES;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.CITY;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.CLAIM_TYPE_CODE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.CONSENT_DATE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.CONTRACT_NUMBER;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.COUNTRY_CODE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.COUNTRY_OF_RESIDENCE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.EVENT_CODE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.EVENT_DATE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.EVENT_LOCATION;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.FORM;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.FORM_FRAUD_CONSENT;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.FORM_NON_USED_TICKET_CONSENT;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INSURED_LUGGAGE_ITEM_OWNER;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INVOLVED_PERSONS;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INVOLVED_PERSON_ID;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INVOLVED_PERSON_RELATIONSHIP;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INVOLVED_PERSON_ROLE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.INVOLVED_PERSON_ROLES;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.PAYMENT_METHOD;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.PRODUCT_PACKAGE_ID;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.PROVIDED;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.SUB_COVERAGE_TYPE_CODE;
import static com.allianz.ta.vega.data.constants.PostClaimsRequestFields.TRIP;
import static com.allianz.ta.vega.data.constants.Roles.AG;
import static com.allianz.ta.vega.data.constants.Roles.BN;
import static com.allianz.ta.vega.data.constants.Roles.BP;
import static com.allianz.ta.vega.data.constants.Roles.FP;
import static com.allianz.ta.vega.data.constants.Roles.IJ;
import static com.allianz.ta.vega.data.constants.Roles.IN;
import static com.allianz.utils.DataUtils.buildEnvPath;
import static com.allianz.utils.StringUtils.generateRandomString;
import static com.allianz.utils.StringUtils.generateRandomStringOnlyDigits;
import static org.assertj.core.api.AssertionsForClassTypes.entry;

import com.allianz.ta.abs.requests.AbsApiProvider;
import com.allianz.ta.vega.data.constants.ApplicationChannel;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.data.constants.CountryOfResidence;
import com.allianz.ta.vega.data.constants.Relationship;
import com.allianz.ta.vega.data.constants.Roles;
import com.allianz.utils.JsonUtils;
import com.allianz.utils.ListUtils;
import com.allianz.utils.StringUtils;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;

@Slf4j
public class PostClaimsData {

  private static final Faker FAKER = new Faker();
  public static final String PERSON_UNINSURED_UNDER_CONTRACT =
      "V24B928CF690799848FBFD5871BA7087401F384653F58126B4F1B5046E851F664B46AD44E80FE0A71FAAB278B6BCF7E07F";
  public static final int ROLES_ARRAY_LIMIT = 4;
  private static final String OPEN_POLICY_CONTRACT_NUMBER = "UMAT2000001126";
  public static final String OPEN_POLICY_INT_CONTRACT = "HS409991003";
  private static final List<String> EVENT_CODE_VALUES = List.of("XP072", "XP137", "XP138", "XP139");
  private static final Map<String, ContractCategory> CATEGORY_RELATED_TO_CONTRACT_NUMBER =
      Map.of("CLAATA100000135", ICS, "UMAT2000001126", OP, "CISL202209260000001", ICF);
  private static final Map<ContractCategory, String>
      SUB_COVERAGE_TYPE_CODE_RELATED_TO_CONTRACT_NUMBER_TYPE =
          Map.of(ICS, "M03025", OP, "M02001", ICF, "M03002");
  private static final String REQUEST_ONLY_REQUIRED_FIELDS_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestOnlyRequiredFields.json");
  private static final String REQUEST_ALL_FIELDS_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestAllFields.json");
  private static final String REQUEST_ALL_FIELDS_SNCF_MEMBER_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestSNCF_MEMBER.json");
  private static final String REQUEST_MULTIPLE_OBJECTS_ARRAY_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestMultipleObjectsArray.json");
  private static final String REQUEST_ALL_FIELDS_DATA_PRIVACY_CONSENT_MISSING_PARAMETERS_PATH =
      buildEnvPath(
          "src/main/resources/data/claims/ClaimRequestMissingParametersForDataPrivacyConsent.json");
  private static final String REQUEST_ALL_FIELDS_DATA_PRIVACY_CONSENT_PATH =
      buildEnvPath(
          "src/main/resources/data/claims/ClaimRequestAllFieldsForDataPrivacyConsent.json");
  private static final String REQUEST_ALL_FIELDS_INSURED_LUGGAGE_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestAllFieldsInsuredLuggage.json");
  private static final String REQUEST_FRAUD_NON_USED_TICKET_CONSENTS_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestFraudNonUsedTicketConsents.json");
  private static final String REQUEST_AT_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestAT.json");
  private static final String REQUEST_BE_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestBE.json");
  private static final String REQUEST_BG_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestBG.json");
  private static final String REQUEST_CH_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestCH.json");
  private static final String REQUEST_CZ_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestCZ.json");
  private static final String REQUEST_DE_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestDE.json");
  private static final String REQUEST_ES_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestES.json");
  private static final String REQUEST_FR_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestFR.json");
  private static final String REQUEST_GB_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestGB.json");
  private static final String REQUEST_HU_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestHU.json");
  private static final String REQUEST_IT_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestIT.json");
  private static final String REQUEST_NL_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestNL.json");
  private static final String REQUEST_HS_PATH =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestHS.json");
  private static final String REQUEST_SNCF =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestSNCF.json");
  private static final String REQUEST_SNCF_RR_CLAIM_TYPE =
      buildEnvPath("src/main/resources/data/claims/ClaimRequestSNCF_RR_CLAIM_TYPE.json");

  public static final int INVOLVED_PERSONS_ARRAY_SIZE =
      JsonUtils.getJsonArraySizeJsonPath(getRequestBodyMultipleObjects(ICS), INVOLVED_PERSONS);

  private static final String PERSON_CREATION_REQUEST =
      "src/main/resources/data/uat/createparties/Person.json";

  private static final Random random = new Random();
  private static String personId;

  public static String getRequestBodyAllFields(ContractCategory contractCategory) {
    String body = getRequestBodyByPath(contractCategory, REQUEST_ALL_FIELDS_PATH);
    if (contractCategory != OP) {
      body = JsonUtils.removeFieldByJsonPath(body, BP_CONTRACT_NUMBER);
    }
    body =
        JsonUtils.changeFieldValueJsonPath(
            body,
            SUB_COVERAGE_TYPE_CODE,
            SUB_COVERAGE_TYPE_CODE_RELATED_TO_CONTRACT_NUMBER_TYPE.get(contractCategory));
    return body;
  }

  public static String getRequestBodyAllFieldsForDataPrivacyConsent(
      ContractCategory contractCategory) {
    String body =
        getRequestBodyByPath(contractCategory, REQUEST_ALL_FIELDS_DATA_PRIVACY_CONSENT_PATH);
    if (contractCategory == ICS) {
      body = JsonUtils.removeFieldByJsonPath(body, BP_CONTRACT_NUMBER);
    }
    return body;
  }

  public static String getRequestBodyOnlyRequiredFields(ContractCategory contractCategory) {
    String requestBody = JsonUtils.extractFromFile(REQUEST_ONLY_REQUIRED_FIELDS_PATH);
    if (contractCategory.equals(OP)) {
      requestBody =
          JsonUtils.changeFieldValueJsonPath(
              requestBody, Map.of(CONTRACT_NUMBER, OPEN_POLICY_CONTRACT_NUMBER));
    } else if (contractCategory.equals(ICS)) {
      requestBody = JsonUtils.removeFieldByJsonPath(requestBody, PRODUCT_PACKAGE_ID);
    }
    return requestBody;
  }

  public static String getRequestBodyMultipleObjects(ContractCategory contractCategory) {
    return getRequestBodyByPath(contractCategory, REQUEST_MULTIPLE_OBJECTS_ARRAY_PATH);
  }

  public static String getRequestBodyMissingParametersForDataPrivacy(
      ContractCategory contractCategory) {
    return getRequestBodyByPath(
        contractCategory, REQUEST_ALL_FIELDS_DATA_PRIVACY_CONSENT_MISSING_PARAMETERS_PATH);
  }

  public static String getRequestBodyInsuredLuggage(ContractCategory contractCategory) {
    String body = getRequestBodyByPath(contractCategory, REQUEST_ALL_FIELDS_INSURED_LUGGAGE_PATH);
    if (contractCategory == ICS) {
      body = JsonUtils.removeFieldByJsonPath(body, BP_CONTRACT_NUMBER);
    }
    body =
        JsonUtils.changeFieldValueJsonPath(
            body,
            Map.ofEntries(
                Map.entry(String.format(INSURED_LUGGAGE_ITEM_OWNER, 0), getNewPersonId()),
                Map.entry(String.format(INSURED_LUGGAGE_ITEM_OWNER, 1), getNewPersonId())));
    return body;
  }

  public static String getRequestBodyFraudNonUserTicketConsents() {
    return JsonUtils.extractFromFile(REQUEST_FRAUD_NON_USED_TICKET_CONSENTS_PATH);
  }

  public static String getRequestBodySNCFMember() {
    return JsonUtils.extractFromFile(REQUEST_ALL_FIELDS_SNCF_MEMBER_PATH);
  }

  private static String getRequestBodyByPath(ContractCategory contractCategory, String path) {
    String requestBody = JsonUtils.extractFromFile(path);
    if (contractCategory.equals(OP)) {
      requestBody =
          JsonUtils.changeFieldValueJsonPath(
              requestBody,
              Map.of(
                  CONTRACT_NUMBER,
                  OPEN_POLICY_CONTRACT_NUMBER,
                  BP_CONTRACT_NUMBER,
                  OPEN_POLICY_CONTRACT_NUMBER));
    }
    return changeAssociationsKeys(requestBody);
  }

  private static String getNewPersonId() {
    if (personId == null) {
      String personRequest =
          JsonUtils.changeFieldValueJsonPath(
              getPersonCreationRequest(),
              Map.of(
                  "firstName",
                  FAKER.name().firstName(),
                  "name",
                  FAKER.name().lastName(),
                  "birthDate",
                  FAKER.date().birthday("yyyy-MM-dd"),
                  "addresses[0].postCode",
                  FAKER.address().postcode(),
                  "addresses[0].city",
                  FAKER.address().city(),
                  "addresses[0].street",
                  FAKER.address().streetAddress(),
                  "addresses[0].streetNumber",
                  FAKER.address().streetAddressNumber(),
                  "preferredContactChannels[0].phoneNumber",
                  '+' + generateRandomStringOnlyDigits(11),
                  "preferredContactChannels[1].email",
                  FAKER.internet().emailAddress()));
      personId = createNewPerson(personRequest);
    }
    return personId;
  }

  private static String getPersonCreationRequest() {
    return JsonUtils.extractFromFile(PERSON_CREATION_REQUEST);
  }

  private static String createNewPerson(String body) {
    return new AbsApiProvider().getAbsContractsRequest().createPerson(body).getSelf();
  }

  public static String getRequestBodyByCountry(CountryOfResidence country) {
    final String FILE_PATH;

    switch (country) {
      case AT:
        FILE_PATH = REQUEST_AT_PATH;
        break;
      case BE:
        FILE_PATH = REQUEST_BE_PATH;
        break;
      case BG:
        FILE_PATH = REQUEST_BG_PATH;
        break;
      case CH:
        FILE_PATH = REQUEST_CH_PATH;
        break;
      case CZ:
        FILE_PATH = REQUEST_CZ_PATH;
        break;
      case DE:
        FILE_PATH = REQUEST_DE_PATH;
        break;
      case ES:
        FILE_PATH = REQUEST_ES_PATH;
        break;
      case FR:
        FILE_PATH = REQUEST_FR_PATH;
        break;
      case GB:
        FILE_PATH = REQUEST_GB_PATH;
        break;
      case HU:
        FILE_PATH = REQUEST_HU_PATH;
        break;
      case IT:
        FILE_PATH = REQUEST_IT_PATH;
        break;
      case NL:
        FILE_PATH = REQUEST_NL_PATH;
        break;
      case HS:
        FILE_PATH = REQUEST_HS_PATH;
        break;
      default:
        throw new IllegalArgumentException("Unsupported country: " + country);
    }
    return JsonUtils.extractFromFile(FILE_PATH);
  }

  public static String getRequestBodySNCF() {
    return JsonUtils.extractFromFile(REQUEST_SNCF);
  }

  public static String getRequestBodySNCFWithRRClaimType() {
    return JsonUtils.extractFromFile(REQUEST_SNCF_RR_CLAIM_TYPE);
  }

  private static String changeAssociationsKeys(String requestBody) {
    requestBody =
        JsonUtils.changeFieldValueJsonPath(
            requestBody,
            Map.ofEntries(
                entry(
                    EVENT_CODE,
                    EVENT_CODE_VALUES.get(new Random().nextInt(EVENT_CODE_VALUES.size()))),
                entry(
                    COUNTRY_OF_RESIDENCE,
                    ListUtils.getRandomObject(CountryOfResidence.values()).name())));
    return requestBody;
  }

  public static String getRandomInvolvedPersonField(String path) {
    return String.format(path, random.nextInt(INVOLVED_PERSONS_ARRAY_SIZE));
  }

  public static String getRandomInvolvedPersonRandomRolePath() {
    int randomPersonIndex = random.nextInt(INVOLVED_PERSONS_ARRAY_SIZE);
    int randomRoleIndex =
        random.nextInt(
            JsonUtils.getJsonArraySizeJsonPath(
                getRequestBodyMultipleObjects(ICS),
                String.format(INVOLVED_PERSON_ROLES, randomPersonIndex)));
    return String.format(INVOLVED_PERSON_ROLE, randomPersonIndex, randomRoleIndex);
  }

  public static String[] getPersonRolesValidForRequest() {
    return Stream.of(IN, IJ, BN, FP, AG, BP).map(Enum::name).toArray(String[]::new);
  }

  public static String getRandomInvolvedPersonRelationship() {
    return String.format(INVOLVED_PERSON_RELATIONSHIP, random.nextInt(INVOLVED_PERSONS_ARRAY_SIZE));
  }

  @DataProvider
  public static Iterator<ContractCategory> getContractCategoryInTest(ITestContext context) {
    List<ContractCategory> scopeData = List.of(ICS, OP);
    if (isSmokeScope(context)) {
      return List.of(ListUtils.getRandomObject(scopeData)).iterator();
    }
    return scopeData.iterator();
  }

  @DataProvider
  public static Iterator<String> getApplicationChannels(ITestContext context) {
    List<String> scopeData =
        Arrays.stream(ApplicationChannel.values()).map(Enum::name).collect(Collectors.toList());
    if (isSmokeScope(context)) {
      return List.of(ListUtils.getRandomObject(scopeData)).iterator();
    }
    return scopeData.iterator();
  }

  @DataProvider
  public static Iterator<String> getApplicationChannelsForOpenPolicyValidation(
      ITestContext context) {
    List<String> scopeData = List.of("AC1", "AC2", "AC3", "AC4", "AC5");
    return scopeData.iterator();
  }

  @DataProvider
  public static Iterator<String> getAllRelationship(ITestContext context) {
    List<String> scopeData =
        Arrays.stream(Relationship.values())
            .map(Relationship::toString)
            .collect(Collectors.toList());
    if (isSmokeScope(context)) {
      return List.of(ListUtils.getRandomObject(scopeData)).iterator();
    }
    return scopeData.iterator();
  }

  @DataProvider
  public static Iterator<String> getAllPaymentMethods(ITestContext context) {
    List<String> scopeData =
        List.of("AmericanExpress", "Mastercard", "Visa", "DebitCard", "Cash", "PayPal", "Other");
    if (isSmokeScope(context)) {
      return List.of(ListUtils.getRandomObject(scopeData)).iterator();
    }
    return scopeData.iterator();
  }

  private static boolean isSmokeScope(ITestContext context) {
    String parameter = context.getCurrentXmlTest().getParameter("suite");
    return parameter != null && parameter.equals("SMOKE");
  }

  @DataProvider
  public static Iterator<String> getRequiredNonEmptyFields() {
    return List.of(
            COUNTRY_OF_RESIDENCE,
            CIRCUMSTANCES,
            CLAIM_TYPE_CODE,
            EVENT_CODE,
            EVENT_DATE,
            COUNTRY_CODE,
            getRandomInvolvedPersonField(INVOLVED_PERSON_ID))
        .iterator();
  }

  @DataProvider
  public static Iterator<String> getRequiredFields() {
    return List.of(
            CONTRACT_NUMBER,
            COUNTRY_OF_RESIDENCE,
            CIRCUMSTANCES,
            CLAIM_TYPE_CODE,
            EVENT_CODE,
            EVENT_DATE,
            EVENT_LOCATION,
            INVOLVED_PERSONS,
            getRandomInvolvedPersonField(INVOLVED_PERSON_ROLES),
            getRandomInvolvedPersonField(INVOLVED_PERSON_ID),
            COUNTRY_CODE,
            PAYMENT_METHOD,
            TRIP,
            FORM)
        .iterator();
  }

  @DataProvider
  public static Iterator<String> getRequiredFieldsForDataPrivacy() {
    return List.of(
            CONTRACT_NUMBER,
            COUNTRY_OF_RESIDENCE,
            CIRCUMSTANCES,
            CLAIM_TYPE_CODE,
            EVENT_CODE,
            EVENT_DATE,
            EVENT_LOCATION,
            INVOLVED_PERSONS,
            getRandomInvolvedPersonField(INVOLVED_PERSON_ROLES),
            getRandomInvolvedPersonField(INVOLVED_PERSON_ID),
            COUNTRY_CODE,
            PAYMENT_METHOD,
            TRIP,
            FORM,
            PROVIDED,
            CONSENT_DATE)
        .iterator();
  }

  @DataProvider
  public static Object[][] getExceededValues() {
    return new Object[][] {
      {SUB_COVERAGE_TYPE_CODE, 10, VR_MAX_LENGTH},
      {COUNTRY_OF_RESIDENCE, 2, VALIDATION_RULE_MAX_LENGTH},
      {CIRCUMSTANCES, 3600, VALIDATION_RULE_MAX_LENGTH},
      {CLAIM_TYPE_CODE, 2, VALIDATION_RULE_MAX_LENGTH},
      {EVENT_CODE, 5, VALIDATION_RULE_MAX_LENGTH},
      {COUNTRY_CODE, 2, VALIDATION_RULE_MAX_LENGTH},
      {CITY, 79, VALIDATION_RULE_MAX_LENGTH},
    };
  }

  @DataProvider
  public static Object[][] getInvalidContractNumbers() {
    return new Object[][] {
      {INT.name(), generateRandomString(12)},
      {INT.name(), generateRandomString(10) + " "},
      {INT.name(), ""},
      {EXT.name(), generateRandomString(21)},
      {EXT.name(), generateRandomString(19) + " "},
      {EXT.name(), ""},
    };
  }

  @DataProvider
  public static Iterator<String> getInvalidDates() {
    return List.of("2000-10-10", "2100-10-10").iterator();
  }

  @DataProvider
  public static Object[][] getParametersNotMatchWithContract() {
    return new Object[][] {
      {CLAIM_TYPE_CODE, "PP"},
      {EVENT_CODE, "XP099"}
    };
  }

  @DataProvider
  public static Iterator<String> getInvalidDraftDocumentId() {
    return List.of("", "  ").iterator();
  }

  @DataProvider
  public static Iterator<String> getNotFoundDraftDocumentId() {
    return List.of(StringUtils.generateRandomString(36), "b2d4247c-ce10-11ed-afa1-0242ac120002")
        .iterator();
  }

  @DataProvider
  public static Iterator<String> getFraudNonUsedTicketConsentsFields() {
    return List.of(FORM_FRAUD_CONSENT, FORM_NON_USED_TICKET_CONSENT).iterator();
  }

  @DataProvider(name = "isReimbursementFeeChangeFlag")
  public Object[][] isReimbursementFeeChangeFlagValues() {
    return new Object[][] {{Boolean.TRUE}, {Boolean.FALSE}};
  }

  public static List<Roles> getExceededRolesArray() {
    List<Roles> roles = Arrays.asList(Roles.values());
    Collections.shuffle(roles);
    return roles.subList(0, ROLES_ARRAY_LIMIT + 1);
  }

  public static ContractCategory getContractCategory(String contractNumber) {
    return CATEGORY_RELATED_TO_CONTRACT_NUMBER.get(contractNumber);
  }
}
