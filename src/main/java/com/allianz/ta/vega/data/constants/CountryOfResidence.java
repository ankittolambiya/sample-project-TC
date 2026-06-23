package com.allianz.ta.vega.data.constants;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum CountryOfResidence {
  AT(false),
  BE(true),
  BG(false),
  CH(false),
  CZ(false),
  DE(false),
  HS(true),
  ES(false),
  FR(true),
  GB(false),
  HR(null),
  HU(false),
  IT(false),
  NL(false),
  RO(null),
  SI(null);

  private final Boolean allRequiredDocumentsNeeded;

  public static List<CountryOfResidence> getCountriesWithRequiredDocumentsNeeded() {
    return Arrays.stream(values())
        .filter(
            countryOfResidence ->
                Boolean.TRUE.equals(countryOfResidence.allRequiredDocumentsNeeded))
        .collect(Collectors.toList());
  }

  public static List<CountryOfResidence> getCountriesWithNoRequiredDocumentsNeeded() {
    return Arrays.stream(values())
        .filter(
            countryOfResidence ->
                Boolean.FALSE.equals(countryOfResidence.allRequiredDocumentsNeeded))
        .collect(Collectors.toList());
  }
}
