# Institute Management System Design

## 1. UML Diagram

## 2. Responsibilities table

| Class | Key Attributes | Key Methods | Responsibility |
| :--- | :--- | :--- | :--- |
| **User** | userId, name, email, password, role, isActive | login(), logout(), resetPassword(), getProfile() | Abstract base for all system users; handles authentication and identity. |
| **Admin** | adminId, department, permissions[] | configureSystem(), manageModules(), generateReports(), overrideSettings() | Full system control; configures global settings, manages all modules. |
| **Teacher** | teacherId, subjectsTaught[], batchesAssigned[], salary | markAttendance(), createExam(), viewTimetable(), submitGrades() | Manages academic delivery; marks attendance, creates and grades exams. |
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
| **SearchService** | — | globalSearch(query): Result[] | Handles cross-module search from the dashboard search bar. |
| **UserManagement** | — | createUser(), updateRole(), deactivateUser(), resetPassword() | Admin tool for CRUD on all user accounts and role assignment. |
| **RolePermission** | roleId, permissionsList[] | hasPermission(), assignPermission(), revokePermission() | Defines what each role can access and do in the system. |
| **Notification** | notifId, userId, message, type, isRead, createdAt | send(), markRead(), dismiss() | System-generated alerts for attendance, fees, results, etc. |
| **AdmissionForm** | formId, studentId, fields{}, submittedAt, status | submit(), review(), approve(), reject() | Customizable form for student admission to the institution. |
| **StudentAdmission**| admissionId, formId, assignedBatch, uniqueIdGenerated | processAdmission(), generateId(), assignBatch() | Handles the full admission workflow for a new student. |

