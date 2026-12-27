## Problem Statement

The primary school management system needs a People domain to manage users, students, teachers, parents/guardians, and enrolments. Module 1 (Academic Setup) provides academic years, terms, grade levels, and school classes, but there is no way to represent the people who populate those classes — students who enrol, teachers who teach, parents/guardians who are responsible for students, or user accounts for authentication. Without this module, there is no link between academic structures and the people they serve, and no foundation for enrolment-based features in later modules.

## Solution

Implement Module 2 (People) as a domain module that provides CRUD lifecycle for User, Student, Teacher, ParentGuardian, and Enrolment entities. Users authenticate to the system; students enrol in classes for academic years with KG1 age validation; teachers are linked to user accounts and can be homeroom teachers; parents/guardians are responsible for one or more students. All entities use UUID primary keys, soft delete, audit columns, and RESTRICT delete rules to preserve data integrity. Endpoints follow the `/api/v1` base path convention with a `people` Swagger tag and standard JSON error envelopes.

## User Stories

1. As a system administrator, I want to create user accounts with a username, email, password, and role, so that people can authenticate to the system.
2. As a system administrator, I want to list all users, so that I can review all accounts in the system.
3. As a system administrator, I want to retrieve a specific user by ID, so that I can view account details.
4. As a system administrator, I want to update a user's details, so that account information can be corrected.
5. As a system administrator, I want to soft-delete a user account, so that access can be removed while preserving audit history.
6. As a school administrator, I want to create a student record linked to a user account and an optional parent/guardian, so that I can register a child in the system.
7. As a school administrator, I want to record a student's birthdate, so that age-based enrolment rules (e.g., KG1 at 3 years old on October 1) can be enforced.
8. As a school administrator, I want to list all students, so that I can review the student population.
9. As a school administrator, I want to retrieve a specific student by ID, so that I can view their details including linked user and parent/guardian.
10. As a school administrator, I want to update a student's details, so that student information can be corrected.
11. As a school administrator, I want to soft-delete a student only when they have no active enrolments (RESTRICT), so that enrolment history is preserved.
12. As a school administrator, I want to create a teacher record linked to a user account with an employee ID and hire date, so that I can register teaching staff.
13. As a school administrator, I want to list all teachers, so that I can review teaching staff.
14. As a school administrator, I want to retrieve a specific teacher by ID, so that I can view their details.
15. As a school administrator, I want to update a teacher's details, so that teacher information can be corrected.
16. As a school administrator, I want to soft-delete a teacher only when they are not assigned as homeroom teacher of any class (RESTRICT), so that class assignments are not orphaned.
17. As a school administrator, I want to create a parent/guardian record linked to a user account with contact details and relationship, so that I can record who is responsible for students.
18. As a school administrator, I want to list all parents/guardians, so that I can review emergency contacts.
19. As a school administrator, I want to retrieve a specific parent/guardian by ID, so that I can view their contact information.
20. As a school administrator, I want to update a parent/guardian's details, so that contact information stays current.
21. As a school administrator, I want to soft-delete a parent/guardian only when they are not responsible for any students (RESTRICT), so that student responsibility records are preserved.
22. As a school administrator, I want to enrol a student in a class for an academic year, so that the student is assigned to a class section.
23. As a school administrator, I want to list all enrolments, so that I can review class rosters.
24. As a school administrator, I want to retrieve a specific enrolment by ID, so that I can view enrolment details.
25. As a school administrator, I want to update an enrolment (change student, class, or year), so that enrolment records can be corrected.
26. As a school administrator, I want KG1 enrolment to validate that the student is 3 years old on October 1 of the academic year's start year, so that age-based admission rules are enforced.
27. As a school administrator, I want enrolment to be prevented when a student is already enrolled in the same class and academic year, so that duplicate enrolments do not occur.
28. As a school administrator, I want all People API endpoints to be documented in Swagger with the `people` tag, so that I can explore and test the APIs without writing client code.
29. As a developer, I want Liquibase to create the People tables with FKs on startup, so that the database schema is consistent across environments.
30. As a developer, I want audit columns and soft delete on all People tables, so that I can track who created or modified records and preserve historical data.

## Implementation Decisions

- **Module**: `people` — a new domain module within the `com.schoolmanagement.people` package, following the package-by-domain convention alongside `academic` and `gradelevel`.
- **Layers**: entity, dto, mapper, repository, service, controller — one package per layer under the people domain package.
- **Entities**: `User` (in `com.schoolmanagement.security`), `Student`, `Teacher`, `ParentGuardian`, `Enrolment` (all in `com.schoolmanagement.people`) — JPA entities with UUID primary keys, snake_case table/column names, soft delete (`deleted_at`), and audit columns (`created_at`, `updated_at`, `created_by`, `updated_by`).
- **User entity**: Located in `com.schoolmanagement.security` alongside existing SecurityConfig, JwtService, JwtAuthenticationFilter, AuthController. Fields: username (unique), email (unique), password (BCrypt), role (enum ADMIN/TEACHER/PARENT/STUDENT), enabled. Links one-to-one to Student/Teacher/ParentGuardian domain records via `user_id` foreign key.
- **Student entity**: Fields: `user_id` (FK to User, unique, nullable), `birthdate` (nullable — for KG1 age validation), `parent_guardian_id` (FK to ParentGuardian, nullable).
- **Teacher entity**: Fields: `user_id` (FK to User, unique, nullable), `employee_id` (unique, nullable), `hire_date` (nullable).
- **ParentGuardian entity**: Fields: `user_id` (FK to User, unique, nullable), `phone` (nullable), `email` (nullable), `relationship` (nullable — father/mother/guardian).
- **Enrolment entity**: Fields: `student_id` (FK to Student), `class_id` (FK to SchoolClass), `academic_year_id` (FK to AcademicYear), `enrolled_at`. Unique constraint on (student_id, class_id, academic_year_id).
- **Primary keys**: UUID, generated by the application, PostgreSQL `uuid` column type.
- **Soft delete**: `deleted_at TIMESTAMP` nullable column on all five entities; JPA `@SQLRestriction("deleted_at is null")` to filter soft-deleted records by default.
- **Audit columns**: Populated via `AuditEntityListener` (already existing in Module 1).
- **Delete constraints**: RESTRICT at the service level — a student cannot be deleted while enrolments exist; a teacher cannot be deleted while assigned as homeroom teacher of a SchoolClass (adds FK `school_class.homeroom_teacher_id → teacher.id` with ON DELETE RESTRICT); a parent/guardian cannot be deleted while students reference them.
- **KG1 age validation**: When enrolling a student into a KG1 class, validates that the student's birthdate is on or before October 1 of the academic year's start year minus 3 years. Throws `BadRequestException` if underage.
- **Liquibase**: New changelog `005-people.xml` included in `db.changelog-master.xml` after `004-school-class.xml`. Creates `user`, `student`, `teacher`, `parent_guardian`, `enrolment` tables with FKs, unique constraints, and RESTRICT delete rules.
- **API base path**: `/api/v1` — endpoints: `/api/v1/users`, `/api/v1/users/{id}`, `/api/v1/people/students`, `/api/v1/people/students/{id}`, `/api/v1/people/teachers`, `/api/v1/people/teachers/{id}`, `/api/v1/people/parents`, `/api/v1/people/parents/{id}`, `/api/v1/people/enrolments`, `/api/v1/people/enrolments/{id}`.
- **Swagger**: `@Tag(name = "people")` on People controllers; `@Tag(name = "Security")` on User controller; `@Operation`, `@Parameter`, `@ApiResponse` on each endpoint.
- **Error handling**: Custom JSON error envelope via pre-existing `@ControllerAdvice` (`GlobalExceptionHandler`) with timestamp, status, error, message, path, and optional validationErrors.
- **DTO naming**: Request suffix (`UserRequest`, `StudentRequest`, `TeacherRequest`, `ParentGuardianRequest`, `EnrolmentRequest`) and Response suffix (`UserResponse`, etc.).
- **MapStruct**: One mapper interface per entity with `@Mapper(componentModel = "spring")`.
- **Lombok**: `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor` on DTOs; `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@SuperBuilder` on entities; `@Slf4j` on services.

## Testing Decisions

- **Test approach**: Test external behavior only — HTTP status codes, response body structure, and business rule enforcement (RESTRICT deletes, duplicate prevention, KG1 age validation).
- **Test seams**: Controller layer (via `@WebMvcTest` with mocked services) as the highest seam; service layer (`@Service` tests with `@Mock` repositories) for business logic; repository layer (`@DataJpaTest` with Testcontainers PostgreSQL) for JPA mappings and constraints.
- **Modules tested**: `security` module (User) and `people` module (Student, Teacher, ParentGuardian, Enrolment), and their services.
- **Test coverage**: Happy path (create/list/get/update/delete), error paths (duplicate user/email, not found, validation failures, RESTRICT delete with dependents, KG1 age check failure), and business rule verification (soft delete excludes records, unique enrolment constraint).
- **Prior art**: Follows `TermControllerTest`, `TermServiceTest`, `TermRepositoryTest` conventions from Module 1.

## Out of Scope

- User authentication (login/register/JWT) — ticket #5, handled by the `security` module; Module 2 provides the `User` entity that ticket #5 will use.
- Subject management and subject-to-grade-level linking (Module 3: Teaching).
- Teacher lesson assignments (Module 3: Teaching).
- Timetable entries (Module 4: Timetable).
- Exams and marks (Module 5: Exams).
- Attendance tracking (Module 6: Attendance).
- Student and teacher leave (Modules 6/7: Leave).
- Teacher salaries (Module 7: Salary).
- Fees and payments (Module 8: Fees).
- Activities (Module 9: Activities).
- Multi-school or multi-campus support.
- Transport, canteen, library, ID cards.

## Further Notes

- The `User` entity is created in Module 2 because Student/Teacher/ParentGuardian require `user_id` foreign keys; ticket #5 (auth) will consume this entity.
- `SchoolClass.homeroom_teacher_id` already exists in Module 1 (nullable, no FK); Module 2 adds the FK constraint `school_class.homeroom_teacher_id → teacher.id` with ON DELETE RESTRICT.
- `ParentGuardian` ↔ `Student` relationship: one ParentGuardian can be responsible for many Students via `student.parent_guardian_id`.
- All decisions in this spec were reached through grilling (shared understanding on User vs domain records, enrolment shape, Swagger tag, RESTRICT deletes).