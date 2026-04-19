package com.ims.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.data.local.entity.*
import com.ims.app.data.repository.*
import com.ims.app.session.UserSession
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(
    val userName: String = "",
    val todaySlots: List<Pair<TimeSlotEntity, SubjectEntity?>> = emptyList(),
    val lowAttendanceSubjects: List<String> = emptyList(),   // student only
    val overallAttendancePct: Int = 100                      // student only
)

class DashboardViewModel(
    private val timetableRepo: TimetableRepository,
    private val attendanceRepo: AttendanceRepository? = null
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState(userName = UserSession.userName))
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    init { loadData() }

    private fun loadData() {
        viewModelScope.launch {
            val batchId = UserSession.batchId.ifEmpty { "b1" }
            val today   = java.time.LocalDate.now().dayOfWeek.name.take(3) // "MON","TUE"…

            timetableRepo.getSlotsByBatch(batchId).collect { slots ->
                val todaySlots = slots.filter { it.day == today }
                val withSubjects = todaySlots.map { slot ->
                    slot to timetableRepo.getSubjectById(slot.subjectId)
                }
                _state.update { it.copy(todaySlots = withSubjects) }
            }
        }

        // Student-only: attendance overview
        if (attendanceRepo != null && UserSession.isStudent) {
            viewModelScope.launch {
                timetableRepo.getAllSubjects().collect { subjects ->
                    var totalPct = 0
                    val lowSubjects = mutableListOf<String>()
                    subjects.forEach { sub ->
                        val pct = attendanceRepo.getStudentAttendancePct(
                            UserSession.userId, UserSession.batchId, sub.subjectId
                        )
                        totalPct += pct
                        if (pct < 85) lowSubjects.add(sub.name)
                    }
                    val avg = if (subjects.isEmpty()) 100 else totalPct / subjects.size
                    _state.update { it.copy(overallAttendancePct = avg, lowAttendanceSubjects = lowSubjects) }
                }
            }
        }
    }
}
