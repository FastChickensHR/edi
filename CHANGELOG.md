# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).
This file is curated by hand — it is not generated from commit messages.
Conventional commits (with `!` for breaking changes) remain the raw feed at
commit level; this file is the canonical, human-readable record.

## Conventions

- One section per released version, newest first.
- Every release section carries a **mandatory Breaking subsection** — written
  explicitly as "none" when there are no breaking changes. This subsection is
  the canonical notice that the compatibility promise below refers to.
- Standard Keep-a-Changelog subsections (Added, Changed, Deprecated, Removed,
  Fixed, Security) are used as applicable.
- On each release cut, the version's section is mirrored into the GitHub
  Release notes.

## Versioning and deprecation policy

Decided in [#205](https://github.com/FastChickensHR/edi/issues/205); recorded
here so consumers can find it.

### Version scheme

- Versions run `1.0.0-beta.N` → `1.0.0`. There is no 0.x line — the curated
  public surface *is* the 1.0 candidate, and the version string names that
  promise. Graduation is a rename (`beta.N` → `1.0.0`), not a renumbering.
- **Lockstep versioning:** the whole reactor shares one version — the
  parent's. There are no per-module versions; a major driven by one module
  re-releases the others unchanged. The empty `fixedwidth` placeholder ships
  at the reactor version, promise-free.
- **Graduation rule:** `1.0.0` is a binary-identical re-release of the final
  beta — nothing but the version string changes. Any other change ships as one
  more `beta.N` first, which becomes the new candidate.

### Compatibility promise

- **Beta → beta: none-with-notice, measured on the binary axis.** Any
  binary-incompatible change is allowed between betas, but never silently:
  every binary break must be enumerated in the release's Breaking subsection
  (a short, explicit list — possibly "none").
- **From `1.0.0` on:** binary compatibility holds within a major version, per
  semver.

### Deprecation policy (post-1.0)

- Removal is **release-based**: a public API is removed only at a major
  version, and only after being marked
  `@Deprecated(since = "1.x", forRemoval = true)` — with a `@deprecated`
  javadoc tag naming the replacement (or stating there is none) — in at least
  one shipped minor release.
- During the beta, deprecation is **optional**: betas may break directly under
  the none-with-notice promise.

## [Unreleased]

### Breaking

- none

## [1.0.0-beta.5] - 2026-12-28

A member's reference numbers now come where a carrier looks for them: before the
dates and the name.

### Added

- `x834`: `CoverageLevelCode` has E1D (`EMPLOYEE_AND_ONE_DEPENDENT`) and E6D
  (`EMPLOYEE_AND_TWO_OR_MORE_DEPENDENTS`).

### Fixed

- `x834`: custom REF extensions (`ref.` fields, and `REF` segments added with
  `BaseMember.addSegment`) are written with the member's other reference numbers,
  before the member's dates and name. They were written after the address, where
  the 834 has no place for them. A `REF` added after a segment of another kind
  stays with that segment, before the coverage.
- `x834`: the subscriber number (`REF*0F`) is written before the policy number
  (`REF*1L`), as the 834 has them.

### Breaking

- `x834`: no signature changes, but the order of a member's `REF` segments in the
  file changes as described above. Saved files compared byte for byte need
  saving again.

## [1.0.0-beta.4] - 2026-12-27

The 834 can now tell a carrier that a dependent is disabled.

### Added

- `x834`: `DependentMember.setHandicapIndicator` and the generator key
  `X834Location.HANDICAP_INDICATOR` fill a dependent's INS10. Left unset, nothing
  is written and the file is the same as before. It is for dependents only: the
  key is ignored on a subscriber's Record.

### Breaking

- none

## [1.0.0-beta.3] - 2026-12-27

Every relationship a dependent can have can now be written on the 834.

### Added

- `x834`: `IndividualRelationshipCode` now has every relationship on the
  005010X220A1 list for INS02 — stepchild (17), adopted child (09), foster
  child (10), ward (15), sponsored dependent (23), collateral dependent (38),
  other relationship (G8) and the rest. "Stepson", "Stepdaughter" and
  "Stepchild" are read as 17.

### Deprecated

- `x834`: `IndividualRelationshipCode.OTHER_RELATED`. Its code, 29, means
  "Significant Other", so that is now `SIGNIFICANT_OTHER`. For a relationship no
  other code describes, use `OTHER_RELATIONSHIP` (G8). The old name still writes
  29.

### Breaking

- `x834`: `IndividualRelationshipCode.fromString("29")` now returns
  `SIGNIFICANT_OTHER` instead of `OTHER_RELATED`. Both write 29; only code that
  compares the constant is affected. No signature changes.

## [1.0.0-beta.2] - 2026-12-26

A dependent's own coverage and reference numbers now reach the generated 834.

### Added

- `x834`: a member's residence address shortcuts now say so in their names —
  `getResidenceLine1`/`getResidenceLine2`/`getResidenceCity`/`getResidenceState`/
  `getResidenceZipCode` and their setters. To read or write any other kind of
  address, use `getAddress(AddressType)` and `addAddress(Address)`.

### Deprecated

- `x834`: `BaseMember.getAddressLine1`/`getAddressLine2`/`getCity`/`getState`/
  `getZipCode` and their setters. They only ever touch the residence address,
  which their names did not say; they now forward to the `getResidence…` /
  `setResidence…` methods and will be removed in a later release.

### Fixed

- `x834`: `X834FileGenerator` now writes a dependent's own coverages (Loop
  2300, the `hd.` fields) and custom REF extensions (`ref.` fields) inside the
  dependent's loop. Both were silently dropped for child Records and written
  for the subscriber only.

### Breaking

- `x834`: `Address` dropped its Lombok-generated `builder()`/`AddressBuilder`,
  all-args constructor and `equals`/`hashCode` in the idiom-guide alignment
  (#262) — it is now a plain bean: construct with the no-arg constructor and
  setters.
- `x834`: the dependent fix under *Fixed* changes the generated file for any
  child Record that already carried `hd.` or `ref.` fields: segments that used
  to be dropped now appear.

## [1.0.0-beta.1] - 2026-08-02

The first tagged release: the curated 1.0 candidate surface, published to
GitHub Packages.

### Breaking

- none (first release)

### Added

- `core` — the format-neutral file kernel: `FileContent`/`Record`/`Field`/
  `Location` and the `FileGenerator`/`FileParser` seam.
- `x834` — the X12 834 (005010X220A1) benefit-enrollment document model:
  builder-based envelope and member loop, the accumulate-never-throw
  `GenerationResult` contract, frozen `X834Location` render keys, the
  `spec/` element dictionary and X12 code-set enums.
- `x999` — X12 999 implementation-acknowledgment parsing (envelope and
  AK1/IK5/AK9 verdict segments).
- `flatfile` — delimited flat-file generate/parse round-trip with a pinned
  CSV convention; `fixedwidth` ships as an empty placeholder package.
- Build gates enforced at `verify`: Spotless (google-java-format), Error
  Prone (errors-only), JaCoCo regression floors, doclint-clean javadoc
  jars, and the japicmp binary-compatibility gate this release baselines.
