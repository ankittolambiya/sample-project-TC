package com.allianz.ta.vega.data.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public enum DocumentSample {
  JPG(4492, "data/uat/documents/testJpg.jpg"),
  JPEG(4492, "data/uat/documents/testJpeg.jpeg"),
  PNG(24487, "data/uat/documents/testPng.png"),
  TIF(24487, "data/uat/documents/testTif.tif"),
  TXT(210, "data/uat/documents/testTxt.txt"),
  RTF(196, "data/uat/documents/testRtf.rtf"),
  DOC(25600, "data/uat/documents/testDoc.doc"),
  DOCX(13695, "data/uat/documents/testDocx.docx"),
  PDF(1109425, "data/uat/documents/testPdf.pdf");

  private final int sizeInBites;
  private final String pathToFile;
}
