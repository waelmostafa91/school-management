# School Management System — Specification

Primary school covering **KG1, KG2, and Grades 1–6**.

## 1. Scope & Out of Scope

### In scope
- Students, parents/guardians, teachers/staff
- Grade levels (KG1–Grade 6) and classes (sections)
- Subjects, lessons, teacher lesson assignments
- Timetables per class
- Exams and marks
- Activities (extracurricular)
- Attendance / absence tracking
- Student sick leave and other leave
- Teacher leave (vacation, sick) and salaries
- School fees and books fees tracking & payments
- Academic year and term management

### Out of scope (v1)
- Multi-school / multi-campus
- Transport / bus tracking
- Canteen / meal management
- Library / book inventory (beyond books fee)
- ID card printing

---

## 2. Feature Modules

### 2.1 Academic Setup
- Manage **Academic Year**s (create, set current/active year)
- Manage **Term**s within an academic year
- Manage **Grade Level**s: KG1, KG2, Grade 1…6 (subjects per grade)
- Manage **Class**es: sections within a grade for a year (e.g. Grade 1-A), assign a homeroom teacher

### 2.2 People
- **Student**: enrol in a class for an academic year, track parent/guardian links
- **Parent / Guardian**: one or more students, contact details, emergency contact
- **Teacher / Staff**: profile, subjects taught, hire date, employment status

### 2.3 Subjects & Lessons
- Manage **Subject**s and which **Grade Level**s they apply to
- **Teacher Lesson Assignment**: assign a teacher to a subject for a class/year
- View a teacher's assigned lessons (teacher's timetable)

### 2.4 Timetable
- Weekly **Timetable** per **Class**: day × period → subject + teacher
- Validate no teacher double-booking in the same period
- Validate no class has two lessons in the same period
- View class timetable and teacher timetable

### 2.5 Exams & Marks
- Create **Exam**s for a subject, class, and term
- Record **Mark**s per student per exam
- Compute term averages / totals per student
- Generate report cards (marks summary per term)

### 2.6 Activities
- Manage **Activity**s (name, type, capacity, supervisor teacher)
- Enrol students in activities
- Track attendance at activity sessions (optional v1)

### 2.7 Attendance & Absence
- Daily **Attendance** per student per class (present / absent / late)
- Class absence summary, student absence history
- Flag students with excessive absence

### 2.8 Student Leave
- Submit/record **Student Leave** (sick leave, personal) with dates and reason
- Approve/reject leave workflow
- Link approved leave to attendance (excused absence)

### 2.9 Teacher Leave & Salaries
- **Teacher Leave**: vacation, sick, personal — dates, type, approve/reject
- **Salary**: monthly salary per teacher for an academic year, mark paid/unpaid
- Salary slip / payment history per teacher

### 2.10 Fees & Payments
- Assess **School Fee** and **Books Fee** per student per academic year (and optional per term)
- Record **Payment**s against fees
- Track outstanding balance per student
- Fee defaulters list
- Optional: fee instalment/payment plan (v2)

---

## 3. Missing Features Identified (not in your original list)

These are gaps worth scheduling as follow-up work. None block v1, but several are commonly needed early.

| # | Feature | Why it matters | Suggested phase |
|---|---------|----------------|-----------------|
| M1 | **Parent / Guardian management** | You need someone to pay fees, receive absence alerts, and give consent. Critical for fees + attendance. | v1 |
| M2 | **Authentication & roles** (admin, teacher, parent, accountant) | Controls who can enter marks, approve leave, or view salaries. | v1 |
| M3 | **Report cards / transcripts** | Parents expect a termly marks summary. | v1 |
| M4 | **Student promotion** (grade advancement at year end) | Moves students from Grade N to N+1 / KG2 to Grade 1. | v2 |
| M5 | **Communication** (SMS/email/portal alerts for absence, fee due, marks published) | Reduces admin phone calls. | v2 |
| M6 | **Exam timetable** (per class, avoids exam clashes) | Needed once exams are scheduled. | v2 |
| M7 | **Grade computation / pass-fail rules** | Primary schools often have promotion criteria. | v2 |
| M8 | **Teacher workload / substitute assignment** | Covers classes when a teacher is on leave. | v2 |
| M9 | **Fee instalments / payment plans** | Parents often pay fees in parts. | v2 |
| M10 | **Audit log** (who changed marks/fees/attendance and when) | Accountability for financial and academic records. | v2 |
| M11 | **Health / medical records** (allergies, conditions, emergency info) | Important for young children. | v2 |
| M12 | **Transport / bus tracking** | Optional, many primary schools run buses. | v3 |
| M13 | **Library / textbook inventory** | Beyond books fee — actual book issuance. | v3 |
| M14 | **Event calendar** (school events, holidays, exam dates) | Shared calendar for staff and parents. | v3 |
| M15 | **ID card generation** | Student and staff identification. | v3 |

---

## 4. Suggested Delivery Order (tickets)

1. Glossary & domain model (`GLOSSARY.md`) ✅
2. Academic setup (years, terms, grade levels, classes)
3. People (students, parents/guardians, teachers)
4. Subjects & teacher lesson assignments
5. Timetable (with clash validation)
6. Exams & marks
7. Attendance & absence
8. Student leave
9. Teacher leave & salaries
10. Fees & payments
11. Activities
12. Report cards
13. Auth & roles
14. Missing features M4–M15 (follow-up phases)

Would you like me to proceed with any of these next? For example:
- Turn the feature modules into GitHub issues using the **wayfinder** skill (needs a GitHub remote)
- Start implementing a module (which one?)
- Draft an ADR for a key decision (e.g. tech stack, fee model)
