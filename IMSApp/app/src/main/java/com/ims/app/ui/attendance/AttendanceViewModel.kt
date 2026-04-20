package com.ims.app.ui.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.data.local.entity.*
import com.ims.app.data.repository.*
import com.ims.app.session.UserSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class AttendanceUiState(
    val batches: List<BatchEntity>          = emptyList(),
    val subjects: List<SubjectEntity>       = emptyList(),
    val students: List<UserEntity>          = emptyList(),
    val selectedBatchId: String             = "",
    val selectedSubjectId: String           = "",
    val marks: Map<String, String>          = emptyMap(),   // studentId → "PRESENT"|"ABSENT"|""
    val lastSessionId: String               = "",
    val lastPresent: Int                    = 0,
    val lastAbsent: Int                     = 0,
    val reportSessions: List<AttendanceSessionEntity> = emptyList(),
    val studentPctMap: Map<String, Int> = emptyMap(), 
    val subjectPctMap: Map<String, Int> = emptyMap()
)

class AttendanceViewModel(
    private val attendanceRepo: AttendanceRepository,
    private val timetableRepo: TimetableRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AttendanceUiState())
    val state: StateFlow<AttendanceUiState> = _state.asStateFlow()

    val markedCount get() = _state.value.marks.values.count { it.isNotEmpty() }
    val totalCount  get() = _state.value.students.size
    val allMarked   get() = markedCount == totalCount && totalCount > 0

    private var studentsJob: Job? = null
    private var reportSessionsJob: Job? = null
    private var reportStudentsJob: Job? = null

    init {
        viewModelScope.launch {
            timetableRepo.getAllBatches().collect { b -> _state.update { it.copy(batches = b) } }
        }
        viewModelScope.launch {
            timetableRepo.getAllSubjects().collect { s -> _state.update { it.copy(subjects = s) } }
        }
    }

    fun selectBatch(id: String) {
        _state.update { current ->
            val batch = current.batches.firstOrNull { it.batchId == id }
            val allowedSubjects = if (batch == null) emptyList() else current.subjects.filter { it.courseId == batch.courseId }
            val nextSubjectId = current.selectedSubjectId.takeIf { selected ->
                selected.isNotEmpty() && allowedSubjects.any { it.subjectId == selected }
            } ?: ""
            current.copy(selectedBatchId = id, selectedSubjectId = nextSubjectId, marks = emptyMap())
        }
        studentsJob?.cancel()
        studentsJob = viewModelScope.launch {
            attendanceRepo.getStudentsByBatch(id).collect { students ->
                _state.update { it.copy(students = students, marks = students.associate { s -> s.userId to "" }) }
            }
        }
    }

    fun selectSubject(id: String) { _state.update { it.copy(selectedSubjectId = id) } }

    fun mark(studentId: String, status: String) {
        _state.update { it.copy(marks = it.marks + (studentId to status)) }
    }

    fun submitAttendance() {
        viewModelScope.launch {
            val today = LocalDate.now().toString()
            val sessionId = attendanceRepo.saveSession(
                batchId   = _state.value.selectedBatchId,
                subjectId = _state.value.selectedSubjectId,
                date      = today,
                teacherId = UserSession.userId,
                records   = _state.value.marks.filter { it.value.isNotEmpty() }
            )
            val present = _state.value.marks.values.count { it == "PRESENT" }
            val absent  = _state.value.marks.values.count { it == "ABSENT" }
            _state.update { it.copy(lastSessionId = sessionId, lastPresent = present, lastAbsent = absent) }
        }
    }

    /** Load attendance report for a batch — all students with their pct per subject. */
    fun loadReport(batchId: String) {
        reportSessionsJob?.cancel()
        reportStudentsJob?.cancel()

        reportSessionsJob = viewModelScope.launch {
            attendanceRepo.getSessionsByBatch(batchId).collect { sessions ->
                _state.update { it.copy(reportSessions = sessions) }
            }
        }
        reportStudentsJob = viewModelScope.launch {
            attendanceRepo.getStudentsByBatch(batchId).collect { students ->
                val pctMap = mutableMapOf<String, Int>()
                val subjectPctMap = mutableMapOf<String, Int>()
                students.forEach { s ->
                    pctMap[s.userId] = attendanceRepo.getStudentOverallAttendancePct(s.userId, batchId)
                    _state.value.subjects.forEach { sub ->
                    val key = "${s.userId}_${sub.subjectId}"
                    subjectPctMap[key] = attendanceRepo.getStudentAttendancePct(s.userId, batchId, sub.subjectId)
                }
                }
                _state.update { it.copy(students = students, studentPctMap = pctMap, subjectPctMap = subjectPctMap) }
            }
        }
    }

    fun subjectsForSelectedBatch(): List<SubjectEntity> {
        val batchId = _state.value.selectedBatchId
        val batch = _state.value.batches.firstOrNull { it.batchId == batchId }
        return if (batch == null) {
            _state.value.subjects
        } else {
            _state.value.subjects.filter { it.courseId == batch.courseId }
        }
    }
}
