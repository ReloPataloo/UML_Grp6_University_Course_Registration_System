# University Course Registration System

## UML Design Project

This repository presents the UML analysis and design for a **University Course Registration System**.

The project covers actors, goals, use cases, an integrated class model, two deep UML slices, Java traces, and a cross-view consistency review. The system centralises course administration and student enrolment while delegating identity verification and university access management to external services.

**Primary deliverables**

- Four textual use cases
- One use-case diagram
- One shared integrated class diagram
- Two deep-slice analyses
- Sequence, communication, object, and Java representations for the deep slices
- A traceability and ownership matrix
- A cross-view consistency review
- Rendered SVG previews of every PlantUML source

---

## Table of Contents

1. [Project in one minute](#project-in-one-minute)
2. [System scope](#system-scope)
3. [Actors and responsibilities](#actors-and-responsibilities)
4. [Use cases](#use-cases)
5. [Integrated system model](#integrated-system-model)
6. [Deep-slice walkthrough](#deep-slice-walkthrough)
7. [Java evidence](#java-evidence)
8. [Consistency review](#consistency-review)
9. [Repository map](#repository-map)
10. [Design decisions and open questions](#design-decisions-and-open-questions)
11. [Viewing the diagrams](#viewing-the-diagrams)
12. [Team ownership](#team-ownership)

---

## Project in one minute

The system supports four main administrative and academic operations:

1. A **Study Administrator** creates courses.
2. A **Student** registers for a course while the registration period is open.
3. A **Study Administrator** manages a teacher departure, suspending affected courses and assigning an approved replacement.
4. A **Study Administrator** closes enrolment inscriptions for a course.

The models apply the following cross-cutting rules:

- Identity verification is external to the registration use cases.
- A student can not be enrolled in the same course twice.
- Course capacity must not be exceeded.
- Registration eligibility, capacity, and period state are rechecked before committing an enrolment.
- Only authorised administrators may manage courses or teacher access.
- Closing inscriptions does not remove existing enrolments.

---

## System scope

The **University Course Registration System** is the system boundary for academic administration and course enrolment.

Inside the system boundary:

- Course and offering management
- Course browsing and registration
- Registration-period management
- Prerequisite and programme-rule checks
- Enrolment and seat reservation
- Teacher-profile and course reassignment workflows
- Administrative access-control operations
- Audit and result recording

Outside the system boundary:

- The **University Identity Service** authenticates users and grants or revokes identity credentials.
- The **Planning Service** participates in closing inscriptions.
- Human approval from a department head or HR may confirm a teacher resignation or replacement.

---

## Actors and responsibilities

| Actor | Main responsibility |
|---|---|
| **Student** | Browse courses, view course requirements, enrol, withdraw, or submit an exceptional request |
| **Teacher** | Inform the administrator of a departure and use assigned course information |
| **Study Administrator** | Create courses, close inscriptions, process departures, manage access, and assign replacements |
| **University Identity Service** | Verify student identity and manage teacher authentication |
| **Planning Service** | Check course and inscription state, then close inscriptions |

[View the use-case diagram](./use-cases/University_Course_registration_Systeme_Usecase.puml)

![System use-case diagram](./diagrams/University_Course_registration_Systeme_Usecase.svg)

---

## Use cases

### UC-01 — Create a Course

The Study Administrator creates a course with a unique code, name, description, credit count, capacity, semester, and optional teacher assignment.

Key success postcondition: the new course exists and can be offered to students.

Key alternatives:

- Required information is missing.
- The course code duplicates an existing code.
- The administrator corrects invalid values and retries.

[Read the full UC-01 specification](./use-cases/UC01.txt)

### UC-02 — Register for a Course

The Student browses available offerings, selects a course, confirms the request, and receives a success or rejection result.

Before a registration is committed, the system checks:

- Whether the student is already enrolled
- Whether registration prerequisites are satisfied
- Whether programme rules are satisfied
- Whether the registration period is still open
- Whether a seat is still available

This makes the last capacity and period checks commit-time guards, reducing overbooking and race conditions.

Key alternatives:

- The course is full.
- The registration period closes before commit.
- The student does not meet one or more requirements.
- The student is already enrolled.

[Read the full UC-02 specification](./use-cases/UC02.txt) · [View its review](./reviews/UC02_review.txt)

### UC-03 — Update the Database after Teacher Departure

A departing Teacher informs the Study Administrator. The administrator revokes authentication, suspends active courses that use the teacher, finds an approved replacement, updates course assignments, and restores the replacement's access.

The profile is deleted only after the departure is confirmed and the affected courses are handled.

Key invariants:

- A course must not remain active without an approved and authorised teacher.
- The departing profile must not be deleted before the effective quit is confirmed.
- If no replacement is found, courses remain suspended rather than active.

[Read the full UC-03 specification](./use-cases/textual_scenario.txt)

### UC-04 — Close Inscriptions

The Study Administrator asks the Planning Service to close inscriptions for a course. The Planning Service verifies the course and its inscription state, then closes it. Existing enrolments remain unchanged.

Key failure cases:

- The course does not exist.
- Inscriptions are already closed.
- The closure operation fails.

[Read the full UC-04 specification](./use-cases/textual_scenario.txt)

---

## Integrated system model

The shared class diagram is the integrated team model. It combines entities and services from the use cases instead of preserving isolated diagrams with no common vocabulary.

[View the shared class diagram source](./model/shared_model.puml)

![Shared integrated class diagram](./diagrams/shared_model.svg)

Important model elements include:

| Element | Responsibility |
|---|---|
| `StudyAdministrator` | Performs course, inscription, access, profile, and audit operations |
| `Student` | Identifies the user and is linked to enrolments |
| `Teacher` / `TeacherProfile` | Represent the staff account and its replaceable profile |
| `AuthenticationCredential` | Represents active or inactive system access |
| `Course` / `Semester` | Represent course data and the academic period |
| `Enrollment` | Links a student to a course |
| `DepartureRequest` | Records and coordinates a teacher departure |
| `PlanningService` | Closes course inscriptions |
| `UniversityIdentityService` | Verifies users and grants or revokes access |
| `AuditRecord` | Provides traceability for administrative changes |

The class diagram deliberately models the external identity service separately. It also represents the course's status and inscription status explicitly, allowing UC-03 and UC-04 to be distinguished without overloading one boolean field.

---

## Deep-slice walkthrough

### Deep slice A — Student course registration

UC-02 is the first deep slice. It is represented in four complementary views:

- [Sequence diagram](./slices/memberA/UC02_sequence.puml) — temporal order and alternative branches
- [Communication diagram](./slices/memberA/UC02_communication.puml) — participants and message numbering
- [Object diagram](./slices/memberA/UC02_Object.puml) — successful object state after enrolment
- [Java trace](./slices/memberA/UC02.java) — structural implementation sketch

![UC-02 sequence diagram](./diagrams/memberA-UC02_sequence.svg)

The sequence begins with the student browsing and selecting an offering. The portal obtains course data and eligibility information. The registration service performs duplicate and eligibility checks. The final records operation atomically rechecks the registration period and capacity, creates the enrolment, and reserves a seat.

![UC-02 object snapshot](./diagrams/memberA-UC02_Object.svg)

The object snapshot demonstrates one concrete success: a student is connected to an offering through a confirmed enrolment, and one seat is reserved. The example values remain internally consistent: 25 enrolled plus 5 available seats equals 30 capacity.

### Deep slice B — Teacher departure and replacement

UC-03 is the second deep slice. It is represented through:

- [Sequence diagram](./slices/memberB/sequence_diagram.puml)
- [Communication diagram](./slices/memberB/communication_diagram.puml)
- [Object diagram](./slices/memberB/object_diagram.puml)
- [Class diagram](./slices/memberB/class_diagram.puml)
- [Java trace](./slices/memberB/javaB.java)

![Teacher departure sequence diagram](./diagrams/memberB-sequence_diagram.svg)

The flow has two important stages:

1. **Departing teacher:** revoke authentication, suspend affected courses, and delete or deactivate the profile according to confirmed departure rules.
2. **Replacement:** search for an eligible candidate, assign the candidate, update course information, and grant teacher access.

If no replacement exists, the courses remain suspended. This prevents an active course from continuing without an authorised teacher.

![Teacher departure class diagram](./diagrams/memberB-class_diagram.svg)

![Teacher departure object snapshot](./diagrams/memberB-object_diagram.svg)

---

## Java evidence

The Java files are compact structural traces:

- [UC-02 Java trace](./slices/memberA/UC02.java)
- [UC-03 Java trace](./slices/memberB/javaB.java)

They show the relationships, operations, result enums, alternative branches, and external service interfaces described by the UML. They are **design evidence**, not a complete executable application:

- Interfaces describe dependencies but are not implemented by a database or UI.
- UI methods are placeholders.
- The atomic behaviour is expressed through method contracts rather than a database transaction implementation.
- No test runner or Java build setup is currently part of the repository.

This distinction should be explicit in the defence: the project demonstrates UML and traceability, while these traces explain how the model could be implemented.

---

## Consistency review

The UC-02 review checks the textual use case against the sequence, communication, object, and Java views.

[Read the UC-02 consistency review](./reviews/UC02_review.txt)

The review concludes **no change needed** because all views describe the same core behaviour:

- Duplicate enrolment is rejected.
- Unmet prerequisites or programme rules are rejected.
- The period and capacity are rechecked during commit.
- Success creates exactly one enrolment and reserves one seat.
- Failure creates neither an enrolment nor a seat reservation.

The review also identifies an evidence limitation: the Java trace is structural and does not constitute an executable concurrency test.

---

## Repository map

| Path | Purpose |
|---|---|
| [README.md](./README.md) | Project overview and oral presentation guide |
| [use-cases/](./use-cases/) | Textual use cases and the use-case diagram |
| [model/shared_model.puml](./model/shared_model.puml) | Integrated team class diagram |
| [slices/memberA/](./slices/memberA/) | UC-02 sequence, communication, object, and Java views |
| [slices/memberB/](./slices/memberB/) | UC-03 sequence, communication, object, class, and Java views |
| [reviews/UC02_review.txt](./reviews/UC02_review.txt) | Cross-view consistency review |
| [ownership.md](./ownership.md) | Ownership and traceability matrix |
| [diagrams/](./diagrams/) | Rendered SVG previews of the PlantUML sources |

---


## Design decisions and open questions

### Decisions captured in the model

- `Enrolment` and `CourseOffering` are kept distinct so one student record can belong to multiple course instances.
- `TeacherProfile`, `AuthenticationCredential`, and `Teacher` are separate concepts because profile state and login access can change independently.
- `DepartureRequest` records a resigning state instead of immediately deleting history.
- `AuditRecord` creates an administrative trace.
- The registration commit is atomic in the specification to prevent duplicate enrolments and capacity races.

### Open questions for the client

- Should a teacher be delete or soft-deleted after departure, and how long should profile data be retained?
- Should a course remain eligible for waitlisting after inscriptions close?
- Can exceptions override prerequisites or programme rules?
- Can a course have multiple teachers?
- Can a course be copied to a later semester?
- What happens to pending enrolments and waitlists when inscriptions close?
- Does access revoke at resignation notice or at the effective quit date?
- How are course materials and assessments handled during suspension?

---

## Viewing the diagrams

All `.puml` files are the editable source of truth. You can:

- Open a `.puml` file directly in VS Code with a PlantUML extension.
- Render it through a PlantUML server or Kroki.
- Read the checked-in SVG preview under [diagrams/](./diagrams/).


---

## Team ownership

The ownership matrix maps use cases, deep slices, UML diagrams, Java traces, and reviews to each team member.

[View the full ownership and traceability matrix](./ownership.md)

| Member | Primary use cases | Deep slice |
|---|---|---|
| `loo0007` | UC-01 Create a Course and UC-02 Register for a Course | UC-02 registration |
| `RAT0052` | UC-03 Teacher departure and UC-04 Close inscriptions | UC-03 teacher replacement |
