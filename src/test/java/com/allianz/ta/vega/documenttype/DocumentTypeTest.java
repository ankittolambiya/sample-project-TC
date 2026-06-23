package com.allianz.ta.vega.documenttype;

import static com.allianz.ta.vega.data.constants.ContractCategory.ICS;
import static com.allianz.ta.vega.data.constants.PostDocumentTypeParameters.DOCUMENT_TYPE;

import com.allianz.ta.vega.data.PostClaimsData;
import com.allianz.ta.vega.data.PostDocumentTypeData;
import com.allianz.ta.vega.data.constants.ContractCategory;
import com.allianz.ta.vega.requests.*;
import com.allianz.ta.vega.steps.TCCSteps;
import com.allianz.utils.JsonUtils;
import io.restassured.http.ContentType;
import org.testng.annotations.*;

public class DocumentTypeTest {
  private final DocumentTypeRequest documentTypeApi =
      new TravelClaimsApiProvider().getDocumentTypeRequest();
  private final TCCSteps tccSteps = new TCCSteps();
  private final TravelClaimsClaimsRequest claimsApi =
      new TravelClaimsApiProvider().getClaimsRequest();
  private final UploadDocumentRequest uploadDocumentApi =
      new DocumentsApiProvider().getUploadDocumentRequest();
  private final ContractCategory contractCategory = ICS;
  private String documentId;
  private String claimNumber;

  @BeforeTest
  public void createClaimAndUploadDocument() {
    String requestBody = PostClaimsData.getRequestBodyAllFields(contractCategory);
    tccSteps.prepareDataInDB(requestBody);
    claimNumber = claimsApi.postClaims(requestBody).getClaimNumber();
    uploadDocumentApi.uploadRandomTestDocumentWithWaiter(
        claimNumber, tccSteps.getTccResponseInformation().getDocumentTemplate());
    documentId = claimsApi.getClaimsByClaimNumber(claimNumber).getDocumentId();
  }

  @Test(
      description = "Change claim's document type",
      dataProvider = "getDocumentTypes",
      dataProviderClass = PostDocumentTypeData.class)
  public void postDocumentType(String documentType) {
    String requestBody = PostDocumentTypeData.getDocumentTypeRequestBody();
    requestBody = JsonUtils.changeFieldValueJsonPath(requestBody, DOCUMENT_TYPE, documentType);
    documentTypeApi
        .postDocumentType(claimNumber, documentId, requestBody, ContentType.JSON)
        .is204NoBody()
        .checkDocumentTypeUpdated(claimNumber, documentType);
  }

  @AfterTest(alwaysRun = true)
  public void cleanDB() {
    tccSteps.clearDataInDB();
  }
}
