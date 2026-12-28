/*
 * Copyright (C) 2025 FastChickensHR <contact@fastchickenshr.com>
 *
 * This file is part of the FastChickensHR project.
 *
 * For license information see the LICENSE file in the root of this project.
 */
package com.fastChickensHR.edi.x834.loop2000;

import com.fastChickensHR.edi.x834.Segment;
import com.fastChickensHR.edi.x834.data.CommunicationNumberQualifier;
import com.fastChickensHR.edi.x834.exception.ValidationException;
import com.fastChickensHR.edi.x834.loop2000.data.EmploymentStatusCode;
import com.fastChickensHR.edi.x834.loop2000.data.GenderCode;
import com.fastChickensHR.edi.x834.loop2000.data.IndividualRelationshipCode;
import com.fastChickensHR.edi.x834.loop2000.data.MaintenanceReasonCode;
import com.fastChickensHR.edi.x834.loop2000.data.MaintenanceTypeCode;
import com.fastChickensHR.edi.x834.loop2000.data.MemberIndicator;
import com.fastChickensHR.edi.x834.loop2000.loop2100A.HealthInformation;
import com.fastChickensHR.edi.x834.loop2000.loop2100A.Income;
import com.fastChickensHR.edi.x834.loop2000.loop2100A.Language;
import com.fastChickensHR.edi.x834.loop2000.loop2100A.MemberCommunication;
import com.fastChickensHR.edi.x834.loop2000.loop2200.Disability;
import com.fastChickensHR.edi.x834.loop2000.loop2300.HealthCoverage;
import com.fastChickensHR.edi.x834.loop2000.loop2310.Provider;
import com.fastChickensHR.edi.x834.loop2000.loop2320.CoordinationOfBenefits;
import com.fastChickensHR.edi.x834.loop2000.loop2700.ReportingCategory;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.Getter;
import lombok.Setter;

/**
 * Base domain class for both primary members and dependents.
 *
 * <p>This is a plain data object describing a person. It is intentionally decoupled from any
 * specific EDI transaction format; serialization to the X12 834 wire format is the responsibility
 * of a dedicated writer (see {@code X834MemberWriter}).
 */
@Getter
@Setter
public abstract class BaseMember {

  /** Creates a member with no fields initialized; used by concrete member subclasses. */
  protected BaseMember() {}

  /**
   * The member's own identifier, emitted as a member-level {@code REF} whose qualifier is {@code
   * memberIdQualifier}.
   */
  protected String memberId;

  /** REF01 for the {@code memberId} REF — states what kind of identifier it is. */
  protected String memberIdQualifier;

  /**
   * REF02 under {@code REF*0F} (zero-F, Subscriber Number) — the subscriber identifier this member
   * enrolls under.
   */
  protected String subscriberNumber;

  /** REF02 under {@code REF*1L} — the group or policy number for this member's enrollment. */
  protected String policyNumber;

  /** NM104 — the member's first name (Loop 2100A NM1). */
  protected String firstName;

  /** NM103 — the member's last name (Loop 2100A NM1). */
  protected String lastName;

  /** NM105 — the member's middle name (Loop 2100A NM1). Optional. */
  protected String middleName;

  /**
   * NM108 — identification code qualifier carried in the member name segment (Loop 2100A NM1), e.g.
   * {@code 34} for a Social Security Number. Must be paired with {@link #nameId}.
   */
  protected String nameIdQualifier;

  /**
   * NM109 — identification code carried in the member name segment (Loop 2100A NM1), e.g. the
   * member's SSN when {@link #nameIdQualifier} is {@code 34}. Must be paired with the qualifier.
   */
  protected String nameId;

  /** DMG02 — the member's birth date, emitted in {@code D8} (CCYYMMDD) format. */
  protected LocalDateTime birthDate;

  /** DMG03 — the member's gender, drawn from the element-1068 code list. */
  protected GenderCode gender;

  /** INS01 — whether this member is the subscriber ({@code Y}) or a dependent ({@code N}). */
  protected MemberIndicator memberIndicator;

  /** INS03 — what kind of maintenance this is (element 875), e.g. addition or termination. */
  protected MaintenanceTypeCode maintenanceTypeCode;

  /**
   * INS04 — why this maintenance is happening (element 1203), e.g. termination of benefits.
   * Optional: the 834 requires a maintenance <em>type</em> on every member, never a reason.
   */
  protected MaintenanceReasonCode maintenanceReasonCode;

  /**
   * INS08 — the member's employment status (element 584). Optional, and member-level: the 220A1 HD
   * segment carries no employment status.
   */
  protected EmploymentStatusCode employmentStatusCode;

  /** DTP*300 — the enrollment signature date for this member's maintenance. */
  protected LocalDateTime enrollmentDate;

  /** DTP*356 — the member's eligibility begin date. */
  protected LocalDateTime coverageStartDate;

  /** DTP*357 — the member's eligibility end date. */
  protected LocalDateTime coverageEndDate;

  /** INS02 — how this member relates to the subscriber (element 1069), e.g. self or spouse. */
  protected IndividualRelationshipCode relationshipCode;

  /**
   * The member's telephone number, emitted in the Loop 2100A {@code PER} under {@link
   * CommunicationNumberQualifier#HOME_PHONE} — the qualifier carriers most often ask for (Anthem's
   * worked examples send {@code PER*IP**HP*<phone>}).
   *
   * <p>A convenience for the common case. To send the number under a different qualifier — work,
   * cellular, alternate — add a {@link MemberCommunication} instead; an explicit communication for
   * a qualifier takes precedence over this field.
   */
  protected String phoneNumber;

  /**
   * The member's email address, emitted in the Loop 2100A {@code PER} under {@link
   * CommunicationNumberQualifier#ELECTRONIC_MAIL}.
   *
   * <p>The same convenience as {@link #phoneNumber}, and overridden the same way by an explicit
   * {@link MemberCommunication}.
   */
  protected String email;

  /**
   * What this member earns (Loop 2100A {@code ICM}). Emitted by {@code X834MemberWriter} after the
   * member's {@code DMG}, and only when present — the 834 sends income only when the sponsor's
   * contract with the payer requires it. A member has at most one, the 834 permitting a single
   * {@code ICM}.
   */
  protected Income income;

  /**
   * This member's health-related status (Loop 2100A {@code HLH}) — tobacco and substance use, plus
   * height and weight. Emitted by {@code X834MemberWriter} after the {@code ICM}, and only when
   * present. A member has at most one, the 834 permitting a single {@code HLH}.
   */
  protected HealthInformation healthInformation;

  /**
   * All of this member's postal addresses, keyed by {@link AddressType}. A member may carry a
   * residence, a mailing address, and others; the writer serializes the types the 834 supports
   * (residence → Loop 2100A, mailing → Loop 2100C).
   */
  private final List<Address> addresses = new ArrayList<>();

  /**
   * Adds a typed address to this member. Multiple types may coexist; adding a second address of a
   * type that already exists replaces the previous one so a member has at most one of each kind.
   *
   * @param address the address to add (ignored if null or has no {@link AddressType})
   */
  public void addAddress(Address address) {
    if (address == null || address.getType() == null) {
      return;
    }
    addresses.removeIf(existing -> existing.getType() == address.getType());
    addresses.add(address);
  }

  /**
   * Looks up this member's address of the given kind. This is the way to ask for a specific address
   * — residence, mailing, or any other {@link AddressType}. The {@code getResidence...} shortcuts
   * below always read the residence address.
   *
   * @param type the address kind to look up
   * @return this member's address of that type, if any
   */
  public Optional<Address> getAddress(AddressType type) {
    return addresses.stream().filter(a -> a.getType() == type).findFirst();
  }

  private Address residenceOrCreate() {
    return getAddress(AddressType.RESIDENCE)
        .orElseGet(
            () -> {
              Address residence = new Address();
              residence.setType(AddressType.RESIDENCE);
              addresses.add(residence);
              return residence;
            });
  }

  // --- Residence address shortcuts (Loop 2100A) ---
  // Each of these reads or writes only the member's RESIDENCE address, as its name says. To read
  // or write any other kind of address (mailing, and so on), use getAddress(AddressType) and
  // addAddress(Address) instead.

  /**
   * Returns the first address line of the member's residence address. Reads the residence address
   * only; for another kind of address use {@link #getAddress(AddressType)}.
   *
   * @return residence line 1, or null when the member has no residence address
   */
  public String getResidenceLine1() {
    return getAddress(AddressType.RESIDENCE).map(Address::getLine1).orElse(null);
  }

  /**
   * Sets the first address line of the member's residence address, creating the residence address
   * if absent. Writes the residence address only; for another kind of address use {@link
   * #addAddress(Address)}.
   *
   * @param value residence line 1
   */
  public void setResidenceLine1(String value) {
    residenceOrCreate().setLine1(value);
  }

  /**
   * Returns the second address line of the member's residence address. Reads the residence address
   * only; for another kind of address use {@link #getAddress(AddressType)}.
   *
   * @return residence line 2, or null when the member has no residence address
   */
  public String getResidenceLine2() {
    return getAddress(AddressType.RESIDENCE).map(Address::getLine2).orElse(null);
  }

  /**
   * Sets the second address line of the member's residence address, creating the residence address
   * if absent. Writes the residence address only; for another kind of address use {@link
   * #addAddress(Address)}.
   *
   * @param value residence line 2
   */
  public void setResidenceLine2(String value) {
    residenceOrCreate().setLine2(value);
  }

  /**
   * Returns the city of the member's residence address. Reads the residence address only; for
   * another kind of address use {@link #getAddress(AddressType)}.
   *
   * @return residence city, or null when the member has no residence address
   */
  public String getResidenceCity() {
    return getAddress(AddressType.RESIDENCE).map(Address::getCity).orElse(null);
  }

  /**
   * Sets the city of the member's residence address, creating the residence address if absent.
   * Writes the residence address only; for another kind of address use {@link
   * #addAddress(Address)}.
   *
   * @param value residence city
   */
  public void setResidenceCity(String value) {
    residenceOrCreate().setCity(value);
  }

  /**
   * Returns the state of the member's residence address. Reads the residence address only; for
   * another kind of address use {@link #getAddress(AddressType)}.
   *
   * @return residence state, or null when the member has no residence address
   */
  public String getResidenceState() {
    return getAddress(AddressType.RESIDENCE).map(Address::getState).orElse(null);
  }

  /**
   * Sets the state of the member's residence address, creating the residence address if absent.
   * Writes the residence address only; for another kind of address use {@link
   * #addAddress(Address)}.
   *
   * @param value residence state
   */
  public void setResidenceState(String value) {
    residenceOrCreate().setState(value);
  }

  /**
   * Returns the ZIP code of the member's residence address. Reads the residence address only; for
   * another kind of address use {@link #getAddress(AddressType)}.
   *
   * @return residence ZIP code, or null when the member has no residence address
   */
  public String getResidenceZipCode() {
    return getAddress(AddressType.RESIDENCE).map(Address::getZipCode).orElse(null);
  }

  /**
   * Sets the ZIP code of the member's residence address, creating the residence address if absent.
   * Writes the residence address only; for another kind of address use {@link
   * #addAddress(Address)}.
   *
   * @param value residence ZIP code
   */
  public void setResidenceZipCode(String value) {
    residenceOrCreate().setZipCode(value);
  }

  // --- Older names for the residence shortcuts, kept so existing callers keep working ---
  // Their names did not say they only ever touch the residence address.

  /**
   * Returns the first address line of the member's residence address.
   *
   * @return residence line 1, or null when the member has no residence address
   * @deprecated reads the residence address only, which this name does not say; use {@link
   *     #getResidenceLine1()}, or {@link #getAddress(AddressType)} for another kind of address
   */
  @Deprecated
  public String getAddressLine1() {
    return getResidenceLine1();
  }

  /**
   * Sets the first address line of the member's residence address, creating the residence address
   * if absent.
   *
   * @param value residence line 1
   * @deprecated writes the residence address only, which this name does not say; use {@link
   *     #setResidenceLine1(String)}, or {@link #addAddress(Address)} for another kind of address
   */
  @Deprecated
  public void setAddressLine1(String value) {
    setResidenceLine1(value);
  }

  /**
   * Returns the second address line of the member's residence address.
   *
   * @return residence line 2, or null when the member has no residence address
   * @deprecated reads the residence address only, which this name does not say; use {@link
   *     #getResidenceLine2()}, or {@link #getAddress(AddressType)} for another kind of address
   */
  @Deprecated
  public String getAddressLine2() {
    return getResidenceLine2();
  }

  /**
   * Sets the second address line of the member's residence address, creating the residence address
   * if absent.
   *
   * @param value residence line 2
   * @deprecated writes the residence address only, which this name does not say; use {@link
   *     #setResidenceLine2(String)}, or {@link #addAddress(Address)} for another kind of address
   */
  @Deprecated
  public void setAddressLine2(String value) {
    setResidenceLine2(value);
  }

  /**
   * Returns the city of the member's residence address.
   *
   * @return residence city, or null when the member has no residence address
   * @deprecated reads the residence address only, which this name does not say; use {@link
   *     #getResidenceCity()}, or {@link #getAddress(AddressType)} for another kind of address
   */
  @Deprecated
  public String getCity() {
    return getResidenceCity();
  }

  /**
   * Sets the city of the member's residence address, creating the residence address if absent.
   *
   * @param value residence city
   * @deprecated writes the residence address only, which this name does not say; use {@link
   *     #setResidenceCity(String)}, or {@link #addAddress(Address)} for another kind of address
   */
  @Deprecated
  public void setCity(String value) {
    setResidenceCity(value);
  }

  /**
   * Returns the state of the member's residence address.
   *
   * @return residence state, or null when the member has no residence address
   * @deprecated reads the residence address only, which this name does not say; use {@link
   *     #getResidenceState()}, or {@link #getAddress(AddressType)} for another kind of address
   */
  @Deprecated
  public String getState() {
    return getResidenceState();
  }

  /**
   * Sets the state of the member's residence address, creating the residence address if absent.
   *
   * @param value residence state
   * @deprecated writes the residence address only, which this name does not say; use {@link
   *     #setResidenceState(String)}, or {@link #addAddress(Address)} for another kind of address
   */
  @Deprecated
  public void setState(String value) {
    setResidenceState(value);
  }

  /**
   * Returns the ZIP code of the member's residence address.
   *
   * @return residence ZIP code, or null when the member has no residence address
   * @deprecated reads the residence address only, which this name does not say; use {@link
   *     #getResidenceZipCode()}, or {@link #getAddress(AddressType)} for another kind of address
   */
  @Deprecated
  public String getZipCode() {
    return getResidenceZipCode();
  }

  /**
   * Sets the ZIP code of the member's residence address, creating the residence address if absent.
   *
   * @param value residence ZIP code
   * @deprecated writes the residence address only, which this name does not say; use {@link
   *     #setResidenceZipCode(String)}, or {@link #addAddress(Address)} for another kind of address
   */
  @Deprecated
  public void setZipCode(String value) {
    setResidenceZipCode(value);
  }

  /**
   * Further segments that belong to <em>this</em> member — notably custom REF extensions. {@code
   * X834MemberWriter} emits the leading REFs with the member's other reference numbers, before its
   * dates and name. From the first segment of any other kind on, they are emitted just before the
   * {@link #addHealthCoverage(HealthCoverage) 2300 coverage block}.
   */
  private final List<Segment> additionalSegments = new ArrayList<>();

  /**
   * Appends a segment to this member — e.g. a custom REF extension. Order is preserved. REFs added
   * before any other kind of segment are the member's reference numbers and are emitted before its
   * dates and name; the rest are emitted just before the coverage block. Health coverage is not a
   * segment here: it is modeled by {@link #addHealthCoverage(HealthCoverage)} and rendered by the
   * writer.
   *
   * @param segment the segment to emit within this member's loop
   */
  public void addSegment(Segment segment) {
    additionalSegments.add(segment);
  }

  /**
   * This member's reporting categories (Loop 2700/2710/2750). Emitted by {@code X834MemberWriter}
   * as an {@code LS*2700} … {@code LE*2700} block after the member's 2300 segments, one {@code
   * LX}/{@code N1*75}/{@code REF} occurrence per entry. Empty for a member that carries none, in
   * which case no block is emitted.
   */
  private final List<ReportingCategory> reportingCategories = new ArrayList<>();

  /**
   * This member's communication numbers (Loop 2100A {@code PER}). Emitted by {@code
   * X834MemberWriter} as a single {@code PER} carrying one qualifier/number pair per entry, after
   * the member's {@code NM1}. Empty for a member that carries none, in which case no {@code PER} is
   * emitted.
   *
   * @see #addCommunication(MemberCommunication)
   */
  private final List<MemberCommunication> communications = new ArrayList<>();

  /**
   * Adds a way to reach this member (Loop 2100A {@code PER}).
   *
   * <p>Order is preserved and determines which element pair each occupies — the first added becomes
   * PER03/04, then PER05/06, then PER07/08. An explicit communication takes precedence over the
   * {@link #phoneNumber}/{@link #email} conveniences when both name the same qualifier. The 834
   * permits at most {@value
   * com.fastChickensHR.edi.x834.loop2000.loop2100A.MemberCommunication#MAX_PER_MEMBER} per member;
   * a member carrying more is rejected when written, not silently truncated.
   *
   * @param communication the communication number to emit (ignored if null)
   */
  public void addCommunication(MemberCommunication communication) {
    if (communication != null) {
      communications.add(communication);
    }
  }

  /**
   * Adds a way to reach this member — convenience for {@link
   * #addCommunication(MemberCommunication)}.
   *
   * @param qualifier what kind of number this is (PER03/05/07)
   * @param number the number itself (PER04/06/08)
   */
  public void addCommunication(CommunicationNumberQualifier qualifier, String number) {
    addCommunication(new MemberCommunication(qualifier, number));
  }

  /**
   * The languages this member uses (Loop 2100A {@code LUI}). Emitted by {@code X834MemberWriter}
   * after the {@code HLH}, one {@code LUI} per entry, in the order added. Empty for a member with
   * none, in which case nothing is emitted.
   *
   * @see #addLanguage(Language)
   */
  private final List<Language> languages = new ArrayList<>();

  /**
   * Adds a language this member uses (Loop 2100A {@code LUI}). Order is preserved.
   *
   * @param language the language to emit (ignored if null)
   */
  public void addLanguage(Language language) {
    if (language != null) {
      languages.add(language);
    }
  }

  /**
   * The disabilities this member has (Loop 2200). Emitted by {@code X834MemberWriter} after the
   * 2100 loops and before the 2300 coverage segments, one {@code DSB}(/{@code DTP}) block per
   * entry. Empty for a member with none, in which case nothing is emitted.
   *
   * @see #addDisability(Disability)
   */
  private final List<Disability> disabilities = new ArrayList<>();

  /**
   * Adds a disability this member has (Loop 2200). Order is preserved.
   *
   * @param disability the disability to emit (ignored if null)
   */
  public void addDisability(Disability disability) {
    if (disability != null) {
      disabilities.add(disability);
    }
  }

  /**
   * The health coverages this member carries (Loop 2300). Emitted by {@code X834MemberWriter} after
   * the member's own segments ({@link #addSegment(Segment)}) and before the 2310 block, one {@code
   * HD}(/{@code DTP*348}/{@code DTP*349}) block per entry. Empty for a member with none, in which
   * case nothing is emitted.
   *
   * @see #addHealthCoverage(HealthCoverage)
   */
  private final List<HealthCoverage> healthCoverages = new ArrayList<>();

  /**
   * Adds a health coverage this member carries (Loop 2300). Order is preserved.
   *
   * @param healthCoverage the coverage to emit (ignored if null)
   */
  public void addHealthCoverage(HealthCoverage healthCoverage) {
    if (healthCoverage != null) {
      healthCoverages.add(healthCoverage);
    }
  }

  /**
   * The providers this member is assigned to (Loop 2310) — typically a primary care physician.
   * Emitted by {@code X834MemberWriter} after the member's 2300 coverage segments and before the
   * 2320 block, one {@code LX}/{@code NM1}(/{@code PLA}) occurrence per entry. Empty for a member
   * with no provider assignment, in which case nothing is emitted.
   *
   * @see #addProvider(Provider)
   */
  private final List<Provider> providers = new ArrayList<>();

  /**
   * Adds a provider this member is assigned to (Loop 2310).
   *
   * <p>Order is preserved, and the {@code LX} assigned number is counted over the emitted
   * occurrences. The 834 permits at most {@value
   * com.fastChickensHR.edi.x834.loop2000.loop2310.Provider#MAX_PER_MEMBER} per member; a member
   * carrying more is rejected when written, not silently truncated.
   *
   * @param provider the provider to emit (ignored if null)
   */
  public void addProvider(Provider provider) {
    if (provider != null) {
      providers.add(provider);
    }
  }

  /**
   * The other plans this member also holds (Loop 2320/2330). Emitted by {@code X834MemberWriter}
   * after the member's 2300 coverage segments, one {@code COB}(/{@code REF}/{@code DTP}/2330 {@code
   * NM1}) block per entry. Empty for a member with no other coverage, in which case nothing is
   * emitted.
   *
   * @see #addCoordinationOfBenefits(CoordinationOfBenefits)
   */
  private final List<CoordinationOfBenefits> coordinationOfBenefits = new ArrayList<>();

  /**
   * Adds another plan this member holds (Loop 2320).
   *
   * <p>Order is preserved. The 834 permits at most {@value
   * com.fastChickensHR.edi.x834.loop2000.loop2320.CoordinationOfBenefits#MAX_PER_MEMBER}
   * occurrences per member; a member carrying more is rejected when written, not silently
   * truncated.
   *
   * @param cob the other coverage to emit (ignored if null)
   */
  public void addCoordinationOfBenefits(CoordinationOfBenefits cob) {
    if (cob != null) {
      coordinationOfBenefits.add(cob);
    }
  }

  /**
   * Adds a reporting category (one Loop 2710/2750 occurrence) to this member. Order is preserved;
   * the {@code LX} assigned number is set at render time over the emitted occurrences.
   *
   * @param category the reporting category to emit (ignored if null)
   */
  public void addReportingCategory(ReportingCategory category) {
    if (category != null) {
      reportingCategories.add(category);
    }
  }

  /**
   * Validates this member has the minimum required fields.
   *
   * @throws ValidationException If validation fails
   */
  public abstract void validate() throws ValidationException;
}
