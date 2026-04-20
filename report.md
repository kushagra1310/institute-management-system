# Institute Management System - Design Report

**Modules implemented:** Dashboard · Timetable · Attendance

---

## 1. UML Class Diagram
![uml-sheet](uml_diagrams/uml1.png) ![uml-sheet](uml_diagrams/uml2.jpg) ![uml-sheet](uml_diagrams/uml3.jpg) ![uml-sheet](uml_diagrams/uml4.jpg) ![uml-sheet](uml_diagrams/uml5.jpg) ![uml-sheet](uml_diagrams/uml6.jpg)

## 2. Responsibilities table

| Class | Key Attributes | Key Methods | Responsibility |
| :--- | :--- | :--- | :--- |
| **User** | userId, name, email, password, role, isActive | login(), logout(), resetPassword(), getProfile() | Abstract base for all system users; handles authentication and identity. |
| **Admin** | adminId, department, permissions[] | configureSystem(), manageModules(), generateReports(), overrideSettings() | Full system control; configures global settings, manages all modules. |
| **Teacher** | teacherId, subjectsTaught[], batchesAssigned[], salary | markAttendance(), createExam(), viewTimetable(), modifyTimeTable(), submitGrades() | Manages academic delivery; marks attendance, creates and grades exams, has ability to modify time table. |
| **Student** | studentId, rollNo, batchId, guardians[], photo, category | viewGrades(), viewAttendance(), payFee(), viewTimetable() | Core academic entity; linked to batch, exams, attendance, finance. |
| **Parent** | parentId, linkedStudentIds[], contactInfo | viewChildAttendance(), viewChildGrades(), receiveMessages() | Read-only stakeholder; monitors child's academic and financial status. |
| **HRManager** | hrId, department | approvePayslip(), manageLeave(), addEmployee(), runPayroll() | Manages full employee lifecycle from onboarding to payroll. |
| **Employee** | employeeId, designation, joiningDate, salary, leaveBalance | applyLeave(), viewPayslip(), updateProfile() | Represents any non-student staff; linked to payroll and leave. |
| **Guardian** | guardianId, relationToStudent, phone, email, address | getContactInfo(), linkToStudent() | Stores emergency and guardian contact info for a student. |
| **Batch** | batchId, name, courseId, studentIds[], startDate, endDate | addStudent(), removeStudent(), getSchedule(), transferStudent() | Groups students for scheduling, attendance, and financial tracking. |
| **Course** | courseId, name, subjects[], duration, totalCredits | addSubject(), removeSubject(), assignBatch(), getCurriculum() | Academic program container; holds subjects, linked to batches. |
| **Subject** | subjectId, name, courseId, credits, isElective, teacherId | getTeacher(), getSyllabus(), isElective() | Individual academic unit within a course; linked to teacher and timetable. |
| **Enrollment** | enrollmentId, studentId, courseId, enrollDate, status | enroll(), drop(), getStatus() | Tracks which student is enrolled in which course and when. |
| **Examination** | examId, title, batchId, subjectId, date, totalMarks, gradingStrategy | scheduleExam(), cancelExam(), publishResults(), generateReport() | Creates and manages exams; delegates grading to a GradingStrategy. |
| **GradingStrategy** | - | calculateGrade(marks, total) | Interface for pluggable grading systems; implemented by GPA, CCE, CWA. |
| **GPAGrading** | gradePoints[] | calculateGrade() | Implements GPA-based grading. |
| **CCEGrading** | continuousEvalWeights[] | calculateGrade() | Implements Continuous Comprehensive Evaluation grading. |
| **CWAGrading** | creditWeights[] | calculateGrade() | Implements Credit Weighted Average grading. |
| **ExamResult** | resultId, examId, studentId, marksObtained, grade, remarks | getGrade(), isPass(), generateMarksheet() | Stores one student's result for one exam. |
| **Report** | reportId, generatedBy, generatedAt, type, data | generate(), export(), filter() | Auto-generated analytical output for exams, attendance, and finance. |
| **Attendance** | attendanceId, batchId, subjectId, date, records[] | markPresent(), markAbsent(), addRemark(), getReport() | Records and manages daily and subject-wise attendance for a batch. |
| **AttendanceRecord**| recordId, studentId, status, remark, timestamp | getStatus(), updateStatus() | Single student's attendance entry for one session. |
| **AttendanceReport**| reportId, type, filters, data[] | generateDaily(), generateMonthly(), generateSubjectWise() | Filterable attendance summary reports. |
| **TimeTable** | timetableId, batchId, academicYear, slots[] | createSlot(), editSlot(), deleteSlot(), checkConflicts() | Manages scheduling for batches; validates teacher and subject conflicts. |
| **TimeSlot** | slotId, day, startTime, endTime, subjectId, teacherId, room | getDetails(), isConflicting(other): Boolean | Single period in the timetable; linked to subject and teacher. |
| **Finance** | financeId, institutionId | collectFee(), trackExpense(), generateStatement(), processDonation() | Central financial manager for fees, expenses, income, and assets. |
| **FeeStructure** | feeId, name, amount, dueDate, applicableBatches[] | applyToStudent(), setDueDate(), categorize() | Defines fee types and amounts; linked to batches and students. |
| **FeeRecord** | recordId, studentId, feeId, amountPaid, paidOn, status | markPaid(), getDefaulters(), issueReceipt() | Tracks per-student fee payment status and history. |
| **Expense** | expenseId, category, amount, date, approvedBy | record(), approve(), getCategory() | Records institutional expenditures by category. |
| **Payroll** | payrollId, employeeId, month, basicSalary, deductions, netPay | calculate(), generatePayslip(), approve(), reject() | Computes and manages monthly salary for employees. |
| **Payslip** | payslipId, payrollId, generatedAt, status | approve(), reject(), download() | Individual salary statement; approved or rejected by HR. |
| **LeaveRecord** | leaveId, employeeId, type, fromDate, toDate, status | apply(), approve(), reject(), getBalance() | Tracks employee leave applications and approvals. |
| **Message** | messageId, senderId, receiverIds[], content, timestamp, isGroup | send(), broadcast(), markRead(), delete() | Intra-system messaging between any user roles. |
| **MessageThread** | threadId, participants[], messages[] | getHistory(), addParticipant() | Groups related messages into a conversation thread. |
| **News** | newsId, title, content, createdBy, createdAt, isPublished | publish(), unpublish(), edit(), delete() | Rich-text news and announcements created by admins. |
| **Comment** | commentId, newsId, authorId, content, createdAt | post(), delete(), moderate() | User comment on a news entry; can be moderated by admin. |
| **Dashboard** | dashboardId, userId, role, widgets[] | loadWidgets(), search(), navigate(), getNotifications() | Central navigation hub; aggregates data from all modules by role. |
| **SearchService** | - | globalSearch(query): Result[] | Handles cross-module search from the dashboard search bar. |
| **UserManagement** | - | createUser(), updateRole(), deactivateUser(), resetPassword() | Admin tool for CRUD on all user accounts and role assignment. |
| **RolePermission** | roleId, permissionsList[] | hasPermission(), assignPermission(), revokePermission() | Defines what each role can access and do in the system. |
| **Notification** | notifId, userId, message, type, isRead, createdAt | send(), markRead(), dismiss() | System-generated alerts for attendance, fees, results, etc. |
| **AdmissionForm** | formId, studentId, fields{}, submittedAt, status | submit(), review(), approve(), reject() | Customizable form for student admission to the institution. |
| **StudentAdmission**| admissionId, formId, assignedBatch, uniqueIdGenerated | processAdmission(), generateId(), assignBatch() | Handles the full admission workflow for a new student. |

## 3. Dynamic Diagrams
### 3.1 Sequence Diagrams
![Sequence Diagram 1](seqdiagram1.png)  
![Sequence Diagram 2](seqdiagram2.png)  
![Sequence Diagram 3](seqdiagram3.png)

### 3.2 State Diagram
State Diagram for Attendance Marking:  
![State Diagram](Attendance.png)

## 4. Design Narrative and Analysis

### 4.1 Design Criteria

**Low Coupling:** Classes reference each other by ID rather than by embedding full objects (e.g., `TimeSlot` holds `subjectId` and `teacherId`, not `Subject` and `Teacher` instances). Service-layer classes (`AttendanceService`, `AuthService`) mediate between screens and data - screens never call the database directly, so neither side is tightly bound to the other.

**High Cohesion:** Each class has exactly one reason to exist. `Attendance` manages a single session's marking data; report generation is fully delegated to `AttendanceReport`. `TimeTable` manages scheduling and conflict detection; it does not touch data persistence. `Dashboard` aggregates by delegating to domain services - it holds no domain logic itself.

**Separation of Concerns:** The sequence diagrams reflect a consistent three-layer split: UI screen → service layer → data layer. For example, `AttendanceScreen` calls `AttendanceService.saveAttendance()`, which coordinates `AttendanceDB` and `NotificationService` - the screen has zero awareness of either. This isolates persistence and notification concerns from display logic.

**Law of Demeter:** No class reaches through another object's internals. `AttendanceService` calls `BatchService.getStudents(batchId)` to retrieve students - it does not navigate `Batch → studentIds[]` itself. `Dashboard` calls `NotificationService.getPending()` - it does not access `Notification` records through a `User` chain. Each interaction is one hop.

---

## 5. Pattern and Anti-Pattern Analysis

### 5.1 Design Patterns used:

**1. Strategy Pattern**
`GradingStrategy` is an interface with three concrete implementations: `GPAGrading`, `CCEGrading`, and `CWAGrading`. `Examination` holds a reference to `GradingStrategy` and delegates grade calculation to it. A new grading system can be introduced by implementing the interface - `Examination` requires no modification. This directly satisfies the Open-Closed Principle.

**2. Facade Pattern**
`AttendanceService` acts as a single entry point over three subsystems: `AttendanceDB`, `NotificationService`, and `BatchService`. The `AttendanceScreen` calls only `saveAttendance(batchId, subjectId, date, records[])` - the service internally coordinates fetching students, inserting records, and dispatching parent alerts. The UI layer is shielded from the complexity of multi-subsystem coordination.

---

### 5.2 Anti-Patterns Identified and Avoided

**1. God Class (avoided)**
`Dashboard` was at risk of becoming a God Class - it is the central hub accessed by all roles. This was avoided by giving it no domain.  
It only aggregates data by delegating to `NotificationService` and `NewsService`, and navigates via `SearchService`. All real work stays in domain classes.

**2. Shotgun Surgery (avoided)**
Hardcoding grading logic inside `Examination` would mean every new grading policy requires modifying the exam class - a textbook Shotgun Surgery risk. The Strategy pattern localises each grading policy to its own class (`GPAGrading`, `CCEGrading`, `CWAGrading`), so adding or changing a grading scheme touches only one file.

---

## 6. Reflection

**Two Strongest Aspects:**

1. **Strategy Pattern for Grading** - The pluggable grading system is the most extensible part of the design. Different institutions using different evaluation schemes (GPA, CCE, credit-weighted) can be supported without any change to the examination workflow. This is an application of the Open-Closed Principle with a clear interface contract.

2. **Three-Layer Architecture** - The Screen to Service to DB separation, visible across all three sequence diagrams, is consistently enforced. This makes each layer independently testable: screens can be tested with mock services, services with mock DBs. It also makes the codebase navigable - there is no ambiguity about where business logic lives.

**Two Weakest Aspects:**

1. **Attendance and Timetable are not linked** - A `TimeSlot` does not reference its corresponding `Attendance` session, and `Attendance` does not reference a `TimeSlot`. This means the system cannot automatically pre-fill attendance context from the active timetable slot, which would be a natural UX improvement. The link must be inferred externally via matching `batchId`, `subjectId`, and date.

2. **No caching strategy on Dashboard** - `Dashboard.loadWidgets()` makes multiple service calls at load time (notifications, news, role-specific data). With a growing dataset, this becomes a latency bottleneck. The design does not define any caching or lazy-loading contract, leaving performance as an unaddressed concern at the design level.

---

## 7. UI/UX Prototype (Task 2)

**Figma File (high fidelity):** https://www.figma.com/design/UDwbX4J4IAqd54pEgWfiAI/High-fidelity-wireframes?node-id=42-104&t=jEzIBJtjzhbaB3fP-1

**Modules prototyped:** Dashboard, Timetable, Attendance  
**Screens:** 11 screens - Wireframes (low-fi) and High-Fidelity mockups.

---

### 7.1 Design Inspirations

**1. Google Classroom**

| UI/UX aspect borrowed | Where applied |
|---|---|
| Color-coded course cards with distinct header colors | Subject color palette used across stat cards and timetable slots |
| Role-differentiated home screens (Teacher vs Student) | Teacher Dashboard surfaces "Mark Attendance" and timetable; Student Dashboard surfaces attendance % and upcoming classes |
| The Creating Slot button for primary creation | "+" button on Teacher Timetable screen to add a new slot |

**2. Google Calendar**

| UI/UX aspect borrowed | Where applied |
|---|---|
| Weekly grid view with time on Y-axis and days on X-axis | Timetable screens - slots rendered as colored blocks in a 6-day grid |
| Tap event to open bottom-sheet detail | Tapping a timetable slot opens a non-navigational bottom sheet showing subject, teacher, room, time |
| Consistent event color across the week | Each subject uses one color across all days - same color in timetable and attendance screens |

**3. Todoist**

| UI/UX aspect borrowed | Where applied |
|---|---|
| Row-by-row item completion with a top progress indicator | Attendance marking screen (S08) - each student marked advances the progress bar |
| Color-coded left border on status rows | Attendance report rows - green border, blue, orange bordered with alert |
| Animated success state on batch completion | Confirmation screen (S09) - checkmark scale-in animation when attendance is saved |

**4. Google Pay**
| UI/UX aspect borrowed | Where applied |
|---|---|
| Confirmation page after successful action | Confirmation page after attendance is marked successfully |   
---

### 7.2 Usability Principles Applied

**Rule 1 - Strive for Consistency**

Consistency is enforced at the design-system level throughout the app:
- Each subject is assigned a single color used identically in timetable cells, attendance screen headers, and report rows - no subject ever changes color across screens.
- The BottomNavBar, card shape (16dp radius), typography scale, and button style (primary → disabled transition) are identical on every screen.
- The dropdowns shown on various pages are of identical size and style, ensuring consistency.
- Overall consistent primary and surface colour scheme used throughout the app.

**Rule 2 - Provide Appropriate Feedback**

The system communicates the result of every user action immediately:
- Attendance marking screen shows a live progress bar that advances with each toggle, so the teacher knows exactly how much is done at any moment.
- After submitting, Confirmation screen explicitly states "Attendance Saved", the present/absent split, and "3 parents notified" - the teacher knows both that the action succeeded and what its downstream effects were.
- The notification bell on the dashboard shows a live badge count so users know about pending alerts without navigating away.

**Rule 3 - Reduce Short-Term Memory (STM) Load**

The design minimises what the user must hold in memory:
- The timetable is shown as a visual weekly grid, not a searchable list - the teacher sees the full week at once and recognises their schedule without recalling individual slots.
- Consistent subject colors mean users identify subjects visually by color, removing the need to read names repeatedly across repeated use.
- The Attendance setup screen auto-fills today's date and pre-selects the current scheduled slot based on the timetable, so the teacher doesn't need to remember or look up which batch and subject are active right now.
