/*
 * Copyright (C) 2025 FastChickensHR <contact@fastchickenshr.com>
 *
 * This file is part of the FastChickensHR project.
 *
 * For license information see the LICENSE file in the root of this project.
 */
package com.fastChickensHR.edi.x834.loop2000.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fastChickensHR.edi.x834.spec.X834Spec;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class IndividualRelationshipCodeTest {

  /**
   * Every constant resolves from its own X12 code, its enum name, and its description — the three
   * round-trips {@link com.fastChickensHR.edi.x834.util.EdiEnumLookup} registers for each constant.
   * Driving this from {@link EnumSource} rather than a hand-listed table also guarantees no
   * constant's name or description silently collides with another's in the shared lookup map. A
   * code comes back as itself: only 29 is shared, between its right name and its outdated one.
   */
  @ParameterizedTest
  @EnumSource(IndividualRelationshipCode.class)
  void resolvesFromCodeNameAndDescription(IndividualRelationshipCode constant) {
    assertEquals(
        constant.getCode(), IndividualRelationshipCode.fromString(constant.getCode()).getCode());
    assertEquals(constant, IndividualRelationshipCode.fromString(constant.name()));
    assertEquals(constant, IndividualRelationshipCode.fromString(constant.getDescription()));
  }

  /** The human-friendly aliases callers actually type resolve to the right constant. */
  @ParameterizedTest
  @MethodSource("aliases")
  void resolvesFromCommonAliases(String input, IndividualRelationshipCode expected) {
    assertEquals(expected, IndividualRelationshipCode.fromString(input));
  }

  private static Stream<Arguments> aliases() {
    return Stream.of(
        Arguments.of("wife", IndividualRelationshipCode.SPOUSE),
        Arguments.of("husband", IndividualRelationshipCode.SPOUSE),
        Arguments.of("son", IndividualRelationshipCode.CHILD),
        Arguments.of("daughter", IndividualRelationshipCode.CHILD),
        Arguments.of("Stepson", IndividualRelationshipCode.STEPSON_OR_STEPDAUGHTER),
        Arguments.of("Stepdaughter", IndividualRelationshipCode.STEPSON_OR_STEPDAUGHTER),
        Arguments.of("Stepchild", IndividualRelationshipCode.STEPSON_OR_STEPDAUGHTER),
        Arguments.of("domesticpartner", IndividualRelationshipCode.LIFE_PARTNER));
  }

  /** Every relationship the 005010X220A1 guide allows in INS02 can be written. */
  @ParameterizedTest
  @ValueSource(
      strings = {
        "01", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16",
        "17", "18", "19", "23", "24", "25", "26", "31", "38", "53", "60", "D2", "G8", "G9"
      })
  void everyCodeTheGuideAllowsIsKnown(String code) {
    assertEquals(code, IndividualRelationshipCode.fromString(code).getCode());
  }

  /** The outdated name still writes 29; the code itself now reads back under its right name. */
  @Test
  @SuppressWarnings("deprecation")
  void theOutdatedNameForTwentyNineStillWorks() {
    assertEquals("29", IndividualRelationshipCode.OTHER_RELATED.getCode());
    assertEquals(
        IndividualRelationshipCode.OTHER_RELATED,
        IndividualRelationshipCode.fromString("Other Related"));
    assertEquals(
        IndividualRelationshipCode.SIGNIFICANT_OTHER, IndividualRelationshipCode.fromString("29"));
  }

  /** The element dictionary lists each relationship once, though two names share 29. */
  @Test
  void theDictionaryListsEachCodeOnce() {
    var codes =
        X834Spec.at("2000 INS02").orElseThrow().codes().stream()
            .map(value -> value.code())
            .toList();
    assertEquals(codes.stream().distinct().toList(), codes);
  }

  /** Null, blank, and unrecognized input are rejected, not silently defaulted. */
  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "not-a-real-value"})
  void rejectsNullEmptyAndUnknown(String input) {
    assertThrows(
        IllegalArgumentException.class, () -> IndividualRelationshipCode.fromString(input));
  }
}
