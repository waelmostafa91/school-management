# Module 1 Spec — Academic Setup

## Problem Statement

The primary school management system needs a foundational academic structure before any other module (students, teachers, lessons, timetable, marks, fees) can function. Schools operating KG1 through Grade 6 need to define academic years, terms within those years, grade levels (KG1–Grade 6), and school classes (sections) with homeroom teacher assignments. Without this module, there is no context for enrolling students, scheduling lessons, recording marks, or assessing fees. The system currently has only a domain glossary and system specification — no implementation exists yet.

## Solution

Implement Module 1 (Academic Setup) as the first domain module of the Spring Boot application. It provides full CRUD lifecycle for Academic Year, Term, Grade Level, and School Class entities, with business rules ensuring data integrity: exactly one active academic year at a time, classes scoped to a grade level within an academic year, and RESTRICT deletes to preserve historical records. All endpoints follow the agreed API conventions (`/api/v1` base path, custom error envelope, Swagger-tagged documentation) and are backed by Liquibase migrations with seed data for grade levels KG1–G6.

## User Stories

1. As a school administrator, I want to create an academic year with a name, start date, and end date, so that I can establish the timeframe for school operations.
2. As a school administrator, I want to list all academic years, so that I can review historical and current school years.
3. As a school administrator, I want to retrieve a specific academic year by its ID, so that I can view its details.
4. As a school administrator, I want to set one academic year as the active/current year, so that the system knows which year current operations apply to.
5. As a school administrator, I want only one academic year to be active at any time, so that there is no ambiguity about which year is current.
6. As a school administrator, I want to retrieve the currently active academic year, so that I can operate within the correct school year context.
7. As a school administrator, I want to create terms (Term 1, Term 2, Term 3) within an academic year, so that I can divide the school year into assessment periods.
8. As a school administrator, I want to list all terms belonging to a specific academic year, so that I can see the term structure for that year.
9. As a school administrator, I want to retrieve a specific term by its ID, so that I can view its details and date range.
10. As a school administrator, I want to update a term's name, dates, or order, so that I can correct or adjust term information.
11. As a school administrator, I want to delete a term only when no exams or attendance records depend on it, so that historical data is preserved.
12. As a school administrator, I want to create grade levels KG1, KG2, and Grade 1 through Grade 6, so that the school's grade structure is defined.
13. As a school administrator, I want to list all grade levels ordered by their level sequence, so that I can see the progression from KG1 to Grade 6.
14. As a school administrator, I want to retrieve a specific grade level by its ID, so that I can view its code and name.
15. As a school administrator, I want to update a grade level's code or name, so that I can correct grade level information.
16. As a school administrator, I want to delete a grade level only when no school classes depend on it, so that class structures are not orphaned.
17. As a school administrator, I want grade levels KG1 through G6 to be pre-seeded in the database, so that I don't have to manually create the standard grade structure.
18. As a school administrator, I want to create a school class (e.g., "Grade 1-A") within a specific grade level and academic year, so that I can organize students into sections.
19. As a school administrator, I want to list all school classes, so that I can see the full class structure.
20. As a school administrator, I want to retrieve a specific school class by its ID, so that I can view its details including grade level, year, and homeroom teacher.
21. As a school administrator, I want to list all classes belonging to a specific grade level, so that I can see sections within that grade.
22. As a school administrator, I want to list all classes belonging to a specific academic year, so that I can see the class structure for that year.
23. As a school administrator, I want to assign a homeroom teacher to a school class, so that each class has a designated responsible teacher.
24. As a school administrator, I want to update a school class's details including its homeroom teacher, so that class assignments can be changed.
25. As a school administrator, I want to delete a school class only when no students are enrolled in it, so that enrolment records are preserved.
26. As a school administrator, I want all academic setup API endpoints to be documented in Swagger, so that I can explore and test the APIs without writing client code.
27. As a school administrator, I want academic setup API responses to follow a standard error envelope, so that I can handle errors consistently across all endpoints.
28. As a developer, I want Liquibase to create the academic setup tables and seed grade levels on application startup, so that the database schema is consistent across environments.
29. As a developer, I want audit columns (created_at, updated_at, created_by, updated_by) on all academic setup tables, so that I can track who created or modified records.
30. As a developer, I want soft delete (deleted_at) on academic setup domain tables, so that records can be logically removed without losing historical data.

## Implementation Decisions

- **Module**: `academic` — single module within the `com.schoolmanagement.academic` package, following the package-by-domain convention.
- **Layers**: entity, dto, mapper, repository, service, controller — one package per layer under the academic domain package.
- **Entities**: `AcademicYear`, `Term`, `GradeLevel`, `SchoolClass` — all JPA entities with UUID primary keys, snake_case table/column names, soft delete (`deleted_at`), and audit columns (`created_at`, `updated_at`, `created_by`, `updated_by`).
- **Primary keys**: UUID, generated by the application (`UUID.randomUUID()`), PostgreSQL `uuid` column type.
- **Soft delete**: `deleted_at TIMESTAMP` nullable column on all four entities; JPA `@Where(clause = "deleted_at is null")` to filter soft-deleted records by default.
- **Audit columns**: Populated via JPA `@PrePersist`/`@PreUpdate` entity listeners using the Spring Security `SecurityContext` current user, falling back to a system user when context is absent.
- **Active year constraint**: Only one `AcademicYear` can have `isActive = true` at a time; activating a year transactionally deactivates all others.
- **Delete constraints**: RESTRICT on foreign keys — a year cannot be deleted if it has classes, a grade level cannot be deleted if it has classes, a term cannot be deleted if it has exams or attendance.
- **Liquibase**: Single `db.changelog-master.xml` including `001-initial-schema.xml` (academic tables) and `010-seed-data.xml` (grade levels KG1–G6, default academic year). Runs on app startup via `spring.liquibase.enabled=true`.
- **API base path**: `/api/v1` — endpoints: `/api/v1/academic-years`, `/api/v1/academic-years/{id}`, `/api/v1/academic-years/{id}/activate`, `/api/v1/academic-years/active`, `/api/v1/academic-years/{yearId}/terms`, `/api/v1/terms/{id}`, `/api/v1/grade-levels`, `/api/v1/grade-levels/{id}`, `/api/v1/school-classes`, `/api/v1/school-classes/{id}`, `/api/v1/grade-levels/{id}/school-classes`, `/api/v1/academic-years/{id}/school-classes`.
- **Swagger**: `@Tag(name = "Academic Setup")` on the controller package; `@Operation`, `@Parameter`, `@ApiResponse` on each endpoint; public access (no auth required) for testing.
- **Error handling**: Custom JSON error envelope via `@ControllerAdvice` with timestamp, status, error, message, path, and optional validationErrors.
- **DTO naming**: Request suffix (`AcademicYearRequest`, `TermRequest`, `GradeLevelRequest`, `SchoolClassRequest`) and Response suffix (`AcademicYearResponse`, etc.).
- **MapStruct**: One mapper interface per entity (`AcademicYearMapper`, `TermMapper`, `GradeLevelMapper`, `SchoolClassMapper`) with `@Mapper(componentModel = "spring")`.
- **Lombok**: `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor` on entities and DTOs; `@Slf4j` on services.
- **Auth**: Endpoints are role-protected per the auth model (ADMIN full access; TEACHER read access to own classes), but Swagger remains public for testing.
- **Module 1 exclusions**: Student enrolment, subjects, teacher lesson assignments, timetable entries, exams, marks, attendance, leave, salaries, fees, payments, and activities are all deferred to Modules 2–9.

## Testing Decisions

- **Test approach**: Test external behavior only — HTTP status codes, response body structure, and business rule enforcement (e.g., only one active year, RESTRICT deletes). Do not test implementation details like specific SQL queries or private methods.
- **Test seams**: Controller layer (via `@WebMvcTest` with mocked services) as the highest seam; service layer (`@Service` tests with `@MockitoBean` repositories) for business logic; repository layer (`@DataJpaTest` with Testcontainers PostgreSQL) for JPA mappings and constraints.
- **Modules tested**: `academic` module only — `AcademicYearController`, `TermController`, `GradeLevelController`, `SchoolClassController`, and their services.
- **Prior art**: No existing tests in the codebase (pre-implementation). Follow standard Spring Boot testing conventions: JUnit 5, MockMvc, Mockito, AssertJ.
- **Test coverage**: Happy path (create/list/get/update/activate), error paths (duplicate active year, delete with dependents, validation failures, not found), and business rule verification (soft delete excludes records, audit columns populated).

## Out of Scope

- Student enrolment into classes (Module 2: People)
- Subject management and subject-to-grade-level linking (Module 3: Teaching)
- Teacher lesson assignments (Module 3: Teaching)
- Timetable entries (Module 4: Timetable)
- Exams and marks (Module 5: Exams)
- Attendance tracking (Module 6: Attendance)
- Student and teacher leave (Modules 6/7: Leave)
- Teacher salaries (Module 7: Salary)
- Fees and payments (Module 8: Fees)
- Activities (Module 9: Activities)
- Authentication implementation details (handled by the `security` module; Module 1 relies on the `User`/`Role` contract)
- Multi-school or multi-campus support
- Transport, canteen, library, ID cards

## Further Notes

- The `SchoolClass.homeroomTeacherId` references a `Teacher` domain record created in Module 2 (People); the foreign key exists but teacher enrolment is not part of Module 1.
- `GradeLevel` entities are pre-seeded via Liquibase; administrators should not need to create standard grade levels manually.
- The default academic year (2026-2027) is seeded and set as active via `010-seed-data.xml`.
- All decisions in this spec were previously ratified through the wayfinder map (GitHub issues #2–#8) and are recorded on map issue #1.
