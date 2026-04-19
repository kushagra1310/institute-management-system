package com.ims.app.ui.navigation

/** All named routes in the app. */
sealed class Screen(val route: String) {
    object Login                   : Screen("login")
    object TeacherDashboard        : Screen("teacher_dashboard")
    object StudentDashboard        : Screen("student_dashboard")
    object TeacherTimetable        : Screen("teacher_timetable")
    object StudentTimetable        : Screen("student_timetable")
    object AddEditSlot             : Screen("add_edit_slot?slotId={slotId}") {
        fun withSlot(slotId: String = "") = "add_edit_slot?slotId=$slotId"
    }
    object SelectBatch             : Screen("select_batch")
    object MarkAttendance          : Screen("mark_attendance/{batchId}/{subjectId}") {
        fun build(batchId: String, subjectId: String) = "mark_attendance/$batchId/$subjectId"
    }
    object AttendanceConfirmation  : Screen("attendance_confirmation/{sessionId}") {
        fun build(sessionId: String) = "attendance_confirmation/$sessionId"
    }
    object AttendanceReport        : Screen("attendance_report/{batchId}") {
        fun build(batchId: String) = "attendance_report/$batchId"
    }
    object StudentAttendanceSummary: Screen("student_attendance_summary")
}
