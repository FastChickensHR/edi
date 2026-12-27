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
 * Enumeration representing Individual Relationship Codes used in the INS02 field of the EDI 834
 * Member Level Detail (INS) segment.
 */
@Getter
public enum IndividualRelationshipCode implements EdiCodeEnum {
  /** Spouse — X12 code "01". */
  SPOUSE("01", "Spouse"),
  /** Child — X12 code "19". */
  CHILD("19", "Child"),
  /**
   * Employee — X12 code "20". Not on the 005010X220A1 list for INS02; a subscriber is {@link
   * #SELF}.
   */
  EMPLOYEE("20", "Employee"),
  /** Disabled Dependent — X12 code "22". Not on the 005010X220A1 list for INS02. */
  DISABLED_DEPENDENT("22", "Disabled Dependent"),
  /** Self — X12 code "18". */
  SELF("18", "Self"),
  /** Life Partner — X12 code "53". */
  LIFE_PARTNER("53", "Life Partner"),
  /** Father or Mother — X12 code "03". */
  FATHER_OR_MOTHER("03", "Father or Mother"),
  /** Grandfather or Grandmother — X12 code "04". */
  GRANDFATHER_OR_GRANDMOTHER("04", "Grandfather or Grandmother"),
  /** Grandson or Granddaughter — X12 code "05". */
  GRANDSON_OR_GRANDDAUGHTER("05", "Grandson or Granddaughter"),
  /** Uncle or Aunt — X12 code "06". */
  UNCLE_OR_AUNT("06", "Uncle or Aunt"),
  /** Nephew or Niece — X12 code "07". */
  NEPHEW_OR_NIECE("07", "Nephew or Niece"),
  /** Cousin — X12 code "08". */
  COUSIN("08", "Cousin"),
  /** Adopted Child — X12 code "09". */
  ADOPTED_CHILD("09", "Adopted Child"),
  /** Foster Child — X12 code "10". */
  FOSTER_CHILD("10", "Foster Child"),
  /** Son-in-law or Daughter-in-law — X12 code "11". */
  SON_IN_LAW_OR_DAUGHTER_IN_LAW("11", "Son-in-law or Daughter-in-law"),
  /** Brother-in-law or Sister-in-law — X12 code "12". */
  BROTHER_IN_LAW_OR_SISTER_IN_LAW("12", "Brother-in-law or Sister-in-law"),
  /** Mother-in-law or Father-in-law — X12 code "13". */
  MOTHER_IN_LAW_OR_FATHER_IN_LAW("13", "Mother-in-law or Father-in-law"),
  /** Brother or Sister — X12 code "14". */
  BROTHER_OR_SISTER("14", "Brother or Sister"),
  /** Ward — X12 code "15". */
  WARD("15", "Ward"),
  /** Stepparent — X12 code "16". */
  STEPPARENT("16", "Stepparent"),
  /** Stepson or Stepdaughter — X12 code "17". */
  STEPSON_OR_STEPDAUGHTER("17", "Stepson or Stepdaughter"),
  /** Sponsored Dependent — X12 code "23". */
  SPONSORED_DEPENDENT("23", "Sponsored Dependent"),
  /** Dependent of a Minor Dependent — X12 code "24". */
  DEPENDENT_OF_A_MINOR_DEPENDENT("24", "Dependent of a Minor Dependent"),
  /** Ex-spouse — X12 code "25". */
  EX_SPOUSE("25", "Ex-spouse"),
  /** Guardian — X12 code "26". */
  GUARDIAN("26", "Guardian"),
  /** Court Appointed Guardian — X12 code "31". */
  COURT_APPOINTED_GUARDIAN("31", "Court Appointed Guardian"),
  /** Collateral Dependent — X12 code "38". */
  COLLATERAL_DEPENDENT("38", "Collateral Dependent"),
  /** Annuitant — X12 code "60". */
  ANNUITANT("60", "Annuitant"),
  /** Trustee — X12 code "D2". */
  TRUSTEE("D2", "Trustee"),
  /** Other Relationship — X12 code "G8". */
  OTHER_RELATIONSHIP("G8", "Other Relationship"),
  /** Other Relative — X12 code "G9". */
  OTHER_RELATIVE("G9", "Other Relative"),
  /** Significant Other — X12 code "29". Not on the 005010X220A1 list for INS02. */
  SIGNIFICANT_OTHER("29", "Significant Other"),
  /**
   * X12 code "29", under a name that does not match it.
   *
   * @deprecated code 29 means "Significant Other"; use {@link #SIGNIFICANT_OTHER} for that, or
   *     {@link #OTHER_RELATIONSHIP} (code "G8") for a relationship no other code describes
   */
  @Deprecated
  OTHER_RELATED("29", "Other Related");

  private final String code;
  private final String description;
  private static final EdiEnumLookup<IndividualRelationshipCode> LOOKUP;

  static {
    LOOKUP =
        new EdiEnumLookup<>(
            IndividualRelationshipCode.class,
            "Individual Relationship Code",
            Map.ofEntries(
                Map.entry("wife", SPOUSE),
                Map.entry("husband", SPOUSE),
                Map.entry("son", CHILD),
                Map.entry("daughter", CHILD),
                Map.entry("stepson", STEPSON_OR_STEPDAUGHTER),
                Map.entry("stepdaughter", STEPSON_OR_STEPDAUGHTER),
                Map.entry("stepchild", STEPSON_OR_STEPDAUGHTER),
                Map.entry("domesticpartner", LIFE_PARTNER)));
  }

  IndividualRelationshipCode(String code, String description) {
    this.code = code;
    this.description = description;
  }

  /**
   * Gets an IndividualRelationshipCode instance from any input string. Matches against codes,
   * names, descriptions, and aliases.
   *
   * @param input the string to look up
   * @return the matching IndividualRelationshipCode
   * @throws IllegalArgumentException if no match is found
   */
  public static IndividualRelationshipCode fromString(String input) {
    return LOOKUP.fromString(input);
  }

  @Override
  public String toString() {
    return code;
  }
}
