# Standards — Code Review (Standards axis)

**Fixed point:** `master` (e1d117952cea07004354de9338f1227f7ac54bf5)  
**Diff:** `git diff --merge-base master` — 24 files changed, 826 insertions, 32 deletions  
**Standards sources:** `SPEC-ACADEMIC-SETUP.md`, `SPEC-PEOPLE.md`. No `CODING_STANDARDS.md` or `CONTRIBUTING.md` exists.  
**Binding rules applied:** documented repo standard wins; baseline smells are judgement calls (never hard violations); skip anything tooling already enforces; pre-existing conditions unchanged by this diff are out of scope.

---

## (a) Documented-standard violations

**None found.** Every hunk in the diff is consistent with the documented standards in `SPEC-ACADEMIC-SETUP.md` and `SPEC-PEOPLE.md`. Checked per standard:

| Standard (source + rule) | Assessment in this diff |
|---|---|
| Package-by-domain `com.schoolmanagement.academic`, layers entity/dto/mapper/repository/service/controller (SPEC-ACADEMIC-SETUP §Impl.) | All new/changed files sit under the correct domain/layer packages. |
| UUID PKs, snake_case table/column names (SPEC-ACADEMIC-SETUP §Impl.) | Unchanged in this diff; no violation introduced. |
| Soft delete `deleted_at` + filter (SPEC-ACADEMIC-SETUP §Impl.) | Unchanged in this diff; codebase uses `@SQLRestriction("deleted_at is null")` consistently on academic entities (pre-existing, not introduced by this diff). Note: SPEC-ACADEMIC-SETUP literally names `@Where(clause = "deleted_at is null")`, while the codebase uses `@SQLRestriction` (matching SPEC-PEOPLE §Impl.). That doc/code gap pre-dates this diff and is not a diff-introduced breach. |
| RESTRICT deletes (SPEC-ACADEMIC-SETUP §Impl., US25; SPEC-PEOPLE §Impl.) | `SchoolClassService.delete` now checks `enrolmentRepository.existsByClassId(id)` before soft-delete, exactly implementing "delete a school class only when no students are enrolled" (US25 / spec line 53). Compliant. |
| Liquibase migrations (SPEC-ACADEMIC-SETUP §Impl.) | New `006-term-order-constraints.xml` added and included in `db.changelog-master.xml`. It drops `chk_term_order_range` and adds `uq_term_year_order (academic_year_id, term_order)`; both objects exist in `003-term.xml`, so the migration references real constraints and runs after `003`. Sound. |
| `/api/v1` base path (SPEC-ACADEMIC-SETUP §Impl.) | Tests assert `/api/v1/...` paths. Compliant. |
| Swagger `@Tag` (SPEC-ACADEMIC-SETUP §Impl.) | Unchanged in this diff. |
| Custom JSON error envelope via `@ControllerAdvice` (SPEC-ACADEMIC-SETUP §Impl.) | Controller tests assert the `timestamp/status/error/message/path` (+ optional `validationErrors`) envelope. Compliant. |
| DTO Request/Response suffixes (SPEC-ACADEMIC-SETUP §Impl.) | `TermRequest`, `GradeLevelRequest`, etc. — unchanged, compliant. |
| MapStruct `@Mapper(componentModel = "spring")` (SPEC-ACADEMIC-SETUP §Impl.) | Unchanged in this diff. |
| Lombok `@Data`/`@Builder`/`@Slf4j` (SPEC-ACADEMIC-SETUP §Impl.; SPEC-PEOPLE refines entities to `@Getter`/`@Setter`/`@SuperBuilder`) | Unchanged in this diff; entities use the SPEC-PEOPLE refinement consistently. |
| Role-protected endpoints (SPEC-ACADEMIC-SETUP §Impl.) | Unchanged in this diff. |

Also compliant (not violations): removal of `@Min`/`@Max` from `TermRequest.order` aligns with the spec's "no fixed limit on `order`" (SPEC-ACADEMIC-SETUP Term javadoc); `SchoolClassService` reaching into `people` repositories is the intended way to enforce US25's enrolment RESTRICT (the enrolment *feature* is deferred to Modules 2–9, but reading enrolment data for the class delete guard is required by Module 1's own story).

---

## (b) Baseline smells (judgement calls — not hard violations)

Per Fowler Refactoring ch.3, each is a "possible X" heuristic. No documented repo standard endorses or suppresses these; they are offered as suggestions, not required fixes.

### Smell 1 — Duplicated Code

`TermService.validateOrder(...)` and `GradeLevelService.validateLevel(...))` are near-identical: both validate `>= 1`, both reject a duplicate on create/change, and both enforce sequential-on-create via `max(...) + 1`.

`TermService.validateOrder` (from `src/main/java/com/schoolmanagement/academic/service/TermService.java`):

```java
    private void validateOrder(UUID academicYearId, Integer order, Term current) {
        if (order == null || order < 1) {
            throw new BadRequestException("Order must be at least 1");
        }

        boolean isNew = current == null;
        boolean changing = !isNew && current.getOrder() != order;

        if ((isNew || changing)
                && termRepository.existsByAcademicYearIdAndOrder(academicYearId, order)) {
            throw new ConflictException("Term order already exists in this academic year: " + order);
        }

        if (isNew) {
            Integer maxOrder = termRepository.findByAcademicYearIdOrderByOrderAsc(academicYearId).stream()
                    .map(Term::getOrder)
                    .max(Comparator.naturalOrder())
                    .orElse(0);
            int expected = maxOrder == 0 ? 1 : maxOrder + 1;
            if (order != expected) {
                throw new BadRequestException("Term orders must be sequential, starting at 1");
            }
        }
    }
```

`GradeLevelService.validateLevel` (from `src/main/java/com/schoolmanagement/gradelevel/service/GradeLevelService.java`):

```java
    private void validateLevel(Integer level, GradeLevel current) {
        if (level == null || level < 1) {
            throw new BadRequestException("Level must be at least 1");
        }

        boolean isNew = current == null;
        boolean changing = !isNew && current.getLevel() != level;

        if ((isNew || changing) && gradeLevelRepository.existsByLevel(level)) {
            throw new ConflictException("Grade level already exists: " + level);
        }

        if (isNew) {
            Integer maxLevel = gradeLevelRepository.findAll().stream()
                    .map(GradeLevel::getLevel)
                    .max(Comparator.naturalOrder())
                    .orElse(0);
            int expected = maxLevel == 0 ? 1 : maxLevel + 1;
            if (level != expected) {
                throw new BadRequestException("Levels must be sequential, starting at 1");
            }
        }
    }
```

Judgement call: extract the shared "unique + sequential-on-create" rule into a common validator/specification if a third entity adopts the same rule. Not required by any documented standard.

### Smell 2 — Mysterious Name

The derived query method names order the bounds as `EndDate...StartDate` but the parameters (and call-site arguments) are `startDate, endDate`. Spring Data binds `?1 → EndDate`, `?2 → StartDate`, so the call produces the correct overlap predicate (`end_date >= startDate AND start_date <= endDate`), but the name/parameter ordering is misleading and reads backwards at the call site.

`AcademicYearRepository` (from `src/main/java/com/schoolmanagement/academic/repository/AcademicYearRepository.java`):

```java
    boolean existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(LocalDate startDate, LocalDate endDate);
```

Call site, `AcademicYearService.create` (from `src/main/java/com/schoolmanagement/academic/service/AcademicYearService.java`):

```java
        if (academicYearRepository.existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(
                request.getStartDate(), request.getEndDate())) {
```

Same pattern repeated in `TermRepository` (from `src/main/java/com/schoolmanagement/academic/repository/TermRepository.java`):

```java
    boolean existsByAcademicYearIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(
            UUID academicYearId, LocalDate startDate, LocalDate endDate);

    boolean existsByAcademicYearIdAndIdNotAndEndDateGreaterThanEqualAndStartDateLessThanEqual(
            UUID academicYearId, UUID id, LocalDate startDate, LocalDate endDate);
```

Judgement call: rename to put `StartDate` before `EndDate` in the method name (or reorder parameters to match the name) so the call site reads naturally. Functionally correct as-is; no tooling enforces this, and no documented standard covers query-method naming.

---

### Considered but not flagged

- `SchoolClassService` importing `com.schoolmanagement.people.repository.{EnrolmentRepository,TeacherRepository}` — cross-module, but required to implement US25's enrolment RESTRICT guard; not a documented-standard breach.
- `006-term-order-constraints.xml` numbered `006` yet included between `003` and `004` in `db.changelog-master.xml` — Liquibase runs by include order (correct: after `003`), so this is cosmetic only.
