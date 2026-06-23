package com.allianz.ta.vega.data.constants;

public class ClaimsValidationRule {

  public static final String VR_MUST_BE_INSURED_UNDER_CONTRACT =
      "Must be insured under the contract";
  public static final String VR_KEEP_TYPE_INTEGER = "Keep the type: integer";
  public static final String VR_PRODUCT_PACKAGE_ID_MUST_BE_PROVIDED =
      "Must be provided for this application channel";
  public static final String VR_MINIMUM_SIZE_VALUE = "Minimum value is %d";
  public static final String VR_MAXIMUM_SIZE_VALUE = "Maximum value is %d";
  public static final String VR_KEEP_FORMAT_INT32 = "Keep the format: int32";
  public static final String VR_UNSUPPORTED_DRAFT_DOCUMENT = "Unsupported draft document";
  public static final String CR_CLAIM_ALREADY_PROCESSED = "Claim is already being processed";
  public static final String VR_REQUIRED_DOCUMENTS_MUST_BE_ATTACHED =
      "Required document types must be attached to the claim";
  public static final String VR_AT_LEAST_1_DOCUMENT_MUST_BE_UPLOADED =
      "At least one document should be uploaded";
  public static final String VR_REQUIRED_DOCUMENT_TYPE_MUST_BE_ATTACHED_TO_THE_CLAIM =
      "Required document types must be attached to the claim: %s";
  public static final String VR_CANNOT_BE_THE_ONLY_DOCUMENT =
      "Documents of type '%s' cannot be the only documents attached to the claim";
  public static final String VR_MIN_ARRAY_ITEMS = "Min %d array item(s)";
  public static final String VR_MAX_ARRAY_ITEMS = "Max %d array item(s)";
  public static final String VR_MIN_LENGTH = "Min %d character(s)";
  public static final String VR_MAX_LENGTH = "Max %d character(s)";
  public static final String VR_OP_BR_CONTRACT_NUMBER =
      "bpContractNumber can only be provided with open policies";
  public static final String VR_TEMPLATE_BLOCKED_BY_BU =
      "Automatic sending of template 'DO - request additional documents' is disabled by business unit";
  public static final String VR_ISO_8601_FORMAT = "Must match ISO 8601 format";
  public static final String VR_MIN_AMOUNT_VALUE = "Minimum value is 0.00";
  public static final String VR_MUST_BE_MULTIPLE_OF_FACTOR =
      "Must be a multiple of the factor 0.01";
  public static final String VR_KEEP_THE_TYPE_BOOLEAN = "Keep the type: boolean";
  public static final String VR_WRONG_FORMAT_BOOLEAN = "Keep the format: boolean";
  public static final String VR_ITEM_OWNER_NOT_NATURAL_PERSON =
      "itemOwner should be an instance of natural person";
  public static final String VR_AT_LEAST_ONE_ADDITIONAL_PARAMETER_REQUIRED =
      "At least one additional search parameter is required";
  public static final String VR_PARAMETERS_BELONG_TO_DIFFERENT_PAYMENT_METHODS =
      "The provided payment parameters belong to different payment methods";
  public static final String VR_OPERATION_ALLOWED_ONLY_FOR_INCOMING_DOCUMENTS =
      "The operation is allowed only for incoming document";
  public static final String VR_MUST_NOT_CONTAIN_NULL_ITEMS = "Must not contain null items";
  public static final String VR_SUB_COVERAGE_TYPE_CODE_MUST_BE_COVERED =
      "Must be covered by the contract for selected claim type and selected event";
  public static final String VR_RECIPIENT_ID_MUST_SPECIFIED =
      "The recipientId must be submitted for this tenant";
  public static final String VR_MUST_CORRESPOND_TO_SNCF_CLAIMS =
      "Must correspond to a ticket present on the contract for SNCF claims";
  public static final String VR_PACKAGE_KEY_CONTRACT_IS_NOT_SMPOP =
      "Package key is not valid for this claim. The package must belong to SMPOP contract";
  public static final String VR_PACKAGE_KEY_PACKAGE_MUST_BELONG_CLAIM_CLASS =
      "Package key is not valid for this claim. The package must belong to claim class";
  public static final String VR_X_CONTENT_ID_REQUIRED_FOR_CUSTOMER_ID =
      "customerId must be provided only when the x-context-id is presented in the header";
  public static final String VR_CUSTOMER_ID_REQUIRED_FOR_X_CONTENT_ID =
      "With x-context-id, customerId is required (single value)";
  public static final String VR_MUST_BE_DEFINED_AS_REQUEST_HEADER =
      "Must be defined as request header";
}
