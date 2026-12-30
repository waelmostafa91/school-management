# Primary School Management

Manages a primary school covering KG1, KG2, and Grades 1 through 6: students, teachers, classes, lessons, exams, marks, activities, attendance, leave, salaries, fees, and timetables.

## Language

**School**:
The single primary school being managed by this system. One installation serves one school.
_Avoid_: institution, campus, organisation

**Academic Year**:
A school year, for example `2026-2027`, within which students are enrolled and fees are assessed. At most one academic year is active at any time. Its start date precedes its end date, and no two academic years have overlapping date ranges.
_Avoid_: school year, session

**Term**:
A subdivision of an **Academic Year** (for example Term 1, Term 2, Term 3) used to group exams, marks, and attendance. A term's dates fall within its academic year, terms within a year do not overlap, and each term has a unique, sequential `order` starting at 1. The number and names of terms are configurable per year.
_Avoid_: semester, quarter

**Grade Level**:
One of KG1, KG2, Grade 1, Grade 2, Grade 3, Grade 4, Grade 5, or Grade 6 by default; an administrator may add or remove grade levels, so the set is configurable rather than fixed. Each grade level has a unique, sequential `level` starting at 1 that defines progression order. Defines which subjects and curriculum apply.
_Avoid_: class, year group, standard

**Class**:
A specific section within a **Grade Level** for an **Academic Year** (for example `Grade 1-A`). A **Class** has one homeroom **Teacher** and many **Student**s. A class belongs to exactly one academic year and is recreated for each year. Its name follows a grade-level-plus-section pattern. A class has a capacity that limits how many students may enrol in it.
_Avoid_: grade, stream, section

**Student**:
A child enrolled in a **Class** for an **Academic Year**. A student has at most one active enrolment in a given academic year.
_Avoid_: pupil, learner, enrollee

**Parent / Guardian**:
A person legally responsible for one or more **Student**s, contacted for absence, fees, and emergencies.
_Avoid_: parent, family, account holder

**Teacher / Staff**:
An employee of the **School** who teaches subjects, is assigned lessons, receives a **Salary**, and may take **Teacher Leave**.
_Avoid_: instructor, educator, faculty

**Subject**:
A teachable subject (for example Mathematics, English, Science, Arabic) assigned to one or more **Grade Level**s.
_Avoid*: course, module, topic

**Lesson**:
A single scheduled teaching session of a **Subject** for a **Class**, delivered by a **Teacher** at a specific day and period.
_Avoid*: session, period, class

**Teacher Lesson Assignment**:
The link that assigns a **Teacher** to teach a **Subject** to a specific **Class** for an **Academic Year**.
_Avoid*: teaching load, allocation

**Timetable**:
The weekly schedule of **Lesson**s for a **Class**, mapping day and period to subject and teacher.
_Avoid*: schedule, roster, planner

**Exam**:
An assessment of a **Subject** for a **Class** within a **Term**, for which **Mark**s are recorded.
_Avoid*: test, assessment

**Enrolment**:
A record that a **Student** is enrolled in a **Class** for an **Academic Year**. Enrolment is rejected if the class is at capacity or soft-deleted; a class or academic year with enrolments cannot be deleted until its enrolments are removed.
_Avoid*: registration, sign-up

**Mark**:
A score a **Student** achieves on an **Exam**, recorded against the **Student**, **Exam**, and **Term**.
_Avoid*: grade, score, result

**Activity**:
An extracurricular or co-curricular activity (for example football, art, music) that **Student**s can join.
_Avoid*: club, extra, enrichment

**Attendance**:
A daily record of whether a **Student** was present or absent in a **Class** on a given date.
_Avoid*: presence, roll call

**Student Leave**:
An authorised absence for a **Student**, such as sick leave, with start and end dates and a reason.
_Avoid*: sick leave, absence application

**Teacher Leave**:
An authorised absence for a **Teacher**, such as vacation or sick leave, with start and end dates and a type.
_Avoid*: vacation, staff leave

**Salary**:
A teacher's pay for a period (usually monthly), linked to a **Teacher** and an **Academic Year**.
_Avoid*: wage, pay, remuneration

**Fee**:
An amount a **Student** owes the **School**, either a **School Fee** or a **Books Fee**, assessed for an **Academic Year**.
_Avoid*: charge, bill, invoice

**School Fee**:
A **Fee** for tuition, assessed per **Academic Year** (and optionally per **Term**).
_Avoid*: tuition fee

**Books Fee**:
A **Fee** for textbooks and materials, assessed per **Academic Year**.
_Avoid*: material fee, textbook fee

**Payment**:
Money paid by a **Parent / Guardian** against one or more **Fee**s.
_Avoid*: transaction, remittance

**User**:
An account that can authenticate to the system, with a role of ADMIN, TEACHER, PARENT, or STUDENT.
_Avoid*: account, profile, login
