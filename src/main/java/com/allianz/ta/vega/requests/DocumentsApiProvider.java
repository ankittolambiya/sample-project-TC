package com.allianz.ta.vega.requests;

import com.allianz.requests.IRequestProvider;

public class DocumentsApiProvider implements IRequestProvider {

  public UploadDocumentRequest getUploadDocumentRequest() {
    return getRequest(new UploadDocumentRequest(""));
  }

  public DownloadDocumentRequest getDownloadDocumentRequest() {
    return getRequest(new DownloadDocumentRequest(""));
  }
}
