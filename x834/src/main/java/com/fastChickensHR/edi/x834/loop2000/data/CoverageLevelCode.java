/*
 * Copyright (C) 2025 FastChickensHR <contact@fastchickenshr.com>
 *
 * This file is part of the FastChickensHR project.
 *
 * For license information see the LICENSE file in the root of this project.
 */
package com.fastChickensHR.edi.x834.loop2000.data;

import com.fastChickensHR.edi.x834.util.EdiCodeEnum;
import com.fastChickensHR.edi.x834.util.EdiEnumLookup;
import java.util.Map;
import lombok.Getter;

/**
 * Enumeration representing Coverage Level Codes used in the HD05 field of the EDI 834 Health
 * Coverage (HD) segment in Loop 2300.
 *
 * <p>Source: HIPAA 005010X220A1 Benefit Enrollment and Maintenance implementation guide.
 */
@Getter
public enum CoverageLevelCode implements EdiCodeEnum {
  /** Children Only — X12 code "CHD". */
  CHILDREN_ONLY("CHD", "Children Only"),
  /** Dependents Only — X12 code "DEP". */
  DEPENDENTS_ONLY("DEP", "Dependents Only"),
  /** Employee and Children — X12 code "ECH". */
  EMPLOYEE_AND_CHILDREN("ECH", "Employee and Children"),
  /** Employee Only — X12 code "EMP". */
  EMPLOYEE_ONLY("EMP", "Employee Only"),
  /** Employee and One Dependent — X12 code "E1D". Some carriers use it only for a non-spouse. */
  EMPLOYEE_AND_ONE_DEPENDENT("E1D", "Employee and One Dependent"),
  /**
   * Employee and Two or More Dependents — X12 code "E6D". Some carriers use it only for
   * non-spouses.
   */
  EMPLOYEE_AND_TWO_OR_MORE_DEPENDENTS("E6D", "Employee and Two or More Dependents"),
  /** Employee and Spouse — X12 code "ESP". */
  EMPLOYEE_AND_SPOUSE("ESP", "Employee and Spouse"),
  /** Family — X12 code "FAM". */
  FAMILY("FAM", "Family"),
  /** Individual — X12 code "IND". */
  INDIVIDUAL("IND", "Individual"),
  /** Spouse and Children — X12 code "SPC". */
  SPOUSE_AND_CHILDREN("SPC", "Spouse and Children"),
  /** Spouse Only — X12 code "SPO". */
  SPOUSE_ONLY("SPO", "Spouse Only"),
  /** Two Party — X12 code "TWO". */
  TWO_PARTY("TWO", "Two Party");

  private final String code;
  private final String description;
  private static final EdiEnumLookup<CoverageLevelCode> LOOKUP;

  static {
    LOOKUP =
        new EdiEnumLookup<>(
            CoverageLevelCode.class,
            "Coverage Level Code",
            Map.<String, CoverageLevelCode>ofEntries(
                Map.entry("kids only", CHILDREN_ONLY),
                Map.entry("child only", CHILDREN_ONLY),
                Map.entry("just children", CHILDREN_ONLY),
                Map.entry("dep only", DEPENDENTS_ONLY),
                Map.entry("just dependents", DEPENDENTS_ONLY),
                Map.entry("ee and children", EMPLOYEE_AND_CHILDREN),
                Map.entry("employee + children", EMPLOYEE_AND_CHILDREN),
                Map.entry("employee+children", EMPLOYEE_AND_CHILDREN),
                Map.entry("parent and children", EMPLOYEE_AND_CHILDREN),
                Map.entry("ee only", EMPLOYEE_ONLY),
                Map.entry("just employee", EMPLOYEE_ONLY),
                Map.entry("self only", EMPLOYEE_ONLY),
                Map.entry("self", EMPLOYEE_ONLY),
                Map.entry("ee and spouse", EMPLOYEE_AND_SPOUSE),
                Map.entry("employee + spouse", EMPLOYEE_AND_SPOUSE),
                Map.entry("employee+spouse", EMPLOYEE_AND_SPOUSE),
                Map.entry("family coverage", FAMILY),
                Map.entry("whole family", FAMILY),
                Map.entry("all family", FAMILY),
                Map.entry("ind", INDIVIDUAL),
                Map.entry("single", INDIVIDUAL),
                Map.entry("spouse + children", SPOUSE_AND_CHILDREN),
                Map.entry("spouse+children", SPOUSE_AND_CHILDREN),
                Map.entry("partner and children", SPOUSE_AND_CHILDREN),
                Map.entry("just spouse", SPOUSE_ONLY),
                Map.entry("partner only", SPOUSE_ONLY),
                Map.entry("2 party", TWO_PARTY),
                Map.entry("two-party", TWO_PARTY),
                Map.entry("couple", TWO_PARTY)));
  }

  CoverageLevelCode(String code, String description) {
    this.code = code;
    this.description = description;
  }

  /**
   * Gets a CoverageLevelCode instance from any input string.
   *
   * @param input the string to look up
   * @return the matching CoverageLevelCode
   * @throws IllegalArgumentException if no match is found
   */
  public static CoverageLevelCode fromString(String input) {
    return LOOKUP.fromString(input);
  }

  @Override
  public String toString() {
    return code;
  }
}
