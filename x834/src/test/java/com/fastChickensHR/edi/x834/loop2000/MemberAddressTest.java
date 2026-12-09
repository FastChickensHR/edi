/*
 * Copyright (C) 2025 FastChickensHR <contact@fastchickenshr.com>
 *
 * This file is part of the FastChickensHR project.
 *
 * For license information see the LICENSE file in the root of this project.
 */
package com.fastChickensHR.edi.x834.loop2000;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** A member's residence shortcuts touch only the residence; any other address is asked for. */
class MemberAddressTest {

  private static Address mailing() {
    Address mailing = new Address();
    mailing.setType(AddressType.MAILING);
    mailing.setLine1("PO BOX 9");
    mailing.setCity("CAPITAL CITY");
    mailing.setState("MN");
    mailing.setZipCode("55999");
    return mailing;
  }

  @Test
  void residenceShortcutsWriteAndReadTheResidenceAddress() {
    Member member = new Member();
    member.setResidenceLine1("1 MAIN ST");
    member.setResidenceLine2("APT 2");
    member.setResidenceCity("ANYTOWN");
    member.setResidenceState("MN");
    member.setResidenceZipCode("55555");

    Address residence = member.getAddress(AddressType.RESIDENCE).orElseThrow();
    assertEquals("1 MAIN ST", residence.getLine1());
    assertEquals("APT 2", residence.getLine2());
    assertEquals("ANYTOWN", residence.getCity());
    assertEquals("MN", residence.getState());
    assertEquals("55555", residence.getZipCode());

    assertEquals("1 MAIN ST", member.getResidenceLine1());
    assertEquals("APT 2", member.getResidenceLine2());
    assertEquals("ANYTOWN", member.getResidenceCity());
    assertEquals("MN", member.getResidenceState());
    assertEquals("55555", member.getResidenceZipCode());
  }

  @Test
  void residenceShortcutsAreNullWithoutAResidence() {
    DependentMember member = new DependentMember();
    member.addAddress(mailing());

    assertNull(member.getResidenceLine1());
    assertNull(member.getResidenceLine2());
    assertNull(member.getResidenceCity());
    assertNull(member.getResidenceState());
    assertNull(member.getResidenceZipCode());
  }

  @Test
  void residenceShortcutsLeaveTheMailingAddressAlone() {
    Member member = new Member();
    member.addAddress(mailing());
    member.setResidenceLine1("1 MAIN ST");
    member.setResidenceCity("ANYTOWN");

    Address mailing = member.getAddress(AddressType.MAILING).orElseThrow();
    assertEquals("PO BOX 9", mailing.getLine1());
    assertEquals("CAPITAL CITY", mailing.getCity());
    assertEquals("1 MAIN ST", member.getResidenceLine1());
    assertEquals("ANYTOWN", member.getResidenceCity());
  }

  @Test
  void aSpecificAddressIsAskedForByKind() {
    Member member = new Member();
    member.setResidenceCity("ANYTOWN");
    member.addAddress(mailing());

    assertEquals(
        "CAPITAL CITY", member.getAddress(AddressType.MAILING).map(Address::getCity).orElse(null));
    assertEquals(
        "ANYTOWN", member.getAddress(AddressType.RESIDENCE).map(Address::getCity).orElse(null));
  }

  @Test
  @SuppressWarnings("deprecation")
  void olderNamesStillReadAndWriteTheResidence() {
    Member member = new Member();
    member.addAddress(mailing());
    member.setAddressLine1("1 MAIN ST");
    member.setAddressLine2("APT 2");
    member.setCity("ANYTOWN");
    member.setState("WI");
    member.setZipCode("53000");

    assertEquals("1 MAIN ST", member.getResidenceLine1());
    assertEquals("APT 2", member.getResidenceLine2());
    assertEquals("ANYTOWN", member.getResidenceCity());
    assertEquals("WI", member.getResidenceState());
    assertEquals("53000", member.getResidenceZipCode());

    assertEquals("1 MAIN ST", member.getAddressLine1());
    assertEquals("APT 2", member.getAddressLine2());
    assertEquals("ANYTOWN", member.getCity());
    assertEquals("WI", member.getState());
    assertEquals("53000", member.getZipCode());

    assertEquals("PO BOX 9", member.getAddress(AddressType.MAILING).orElseThrow().getLine1());
  }
}
