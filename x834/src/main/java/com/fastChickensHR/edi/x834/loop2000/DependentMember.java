/*
 * Copyright (C) 2025 FastChickensHR <contact@fastchickenshr.com>
 *
 * This file is part of the FastChickensHR project.
 *
 * For license information see the LICENSE file in the root of this project.
 */
package com.fastChickensHR.edi.x834.loop2000;

import com.fastChickensHR.edi.x834.exception.ValidationException;
import com.fastChickensHR.edi.x834.loop2000.data.HandicapIndicator;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a dependent in a benefit enrollment. Cannot have dependents of its own.
 *
 * <p>Pure domain object; X12 834 serialization is handled by {@code X834MemberWriter}.
 */
@Setter
@Getter
public class DependentMember extends BaseMember {
  private Member primaryMember;

  /**
   * INS10 — whether the dependent is disabled (element 1073). Optional: leave it null when it isn't
   * known, and nothing is written.
   */
  private HandicapIndicator handicapIndicator;

  /** Creates a dependent with no fields set; callers populate it afterwards. */
  public DependentMember() {
    // No-arg constructor; the X12 834 context is no longer a concern of the domain model.
  }

  @Override
  public void validate() throws ValidationException {
    if (relationshipCode == null) {
      throw new ValidationException("Dependent must have a relationship code");
    }
  }
}
