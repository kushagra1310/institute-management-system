package com.ims.app.ui.timetable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.data.local.entity.*
import com.ims.app.data.repository.TimetableRepository
import com.ims.app.session.UserSession
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class TimetableUiState(
    val slots: List<TimeSlotEntity>      = emptyList(),
    val allSlots: List<TimeSlotEntity>   = emptyList(),
    val subjects: List<SubjectEntity>    = emptyList(),
    val batches: List<BatchEntity>       = emptyList(),
    val selectedBatchId: String          = "ALL",
    val selectedSubjectId: String        = "ALL",
    val conflictMessage: String?         = null,
    val saveSuccess: Boolean             = false,
    val isLoading: Boolean               = false
)

class TimetableViewModel(private val repo: TimetableRepository) : ViewModel() {

    private val _state = MutableStateFlow(TimetableUiState())
    val state: StateFlow<TimetableUiState> = _state.asStateFlow()

    val days = listOf("MON","TUE","WED","THU","FRI","SAT")

    init {
        viewModelScope.launch {
            repo.getAllBatches().collect { batches ->
                _state.update {
                    val nextSelectedBatch = when {
                        UserSession.isStudent && UserSession.batchId.isNotEmpty() -> UserSession.batchId
                        it.selectedBatchId == "ALL" -> "ALL"
                        batches.any { b -> b.batchId == it.selectedBatchId } -> it.selectedBatchId
                        else -> "ALL"
                    }
                    it.copy(batches = batches, selectedBatchId = nextSelectedBatch)
                }
            }
        }
        viewModelScope.launch {
            val subjectsFlow = if (UserSession.isTeacher)
                repo.getSubjectsByTeacher(UserSession.userId)
            else repo.getAllSubjects()

            subjectsFlow.collect { subs -> _state.update { it.copy(subjects = subs) } }
        }
        viewModelScope.launch {
            repo.getAllSlots().collect { all ->
                _state.update { it.copy(allSlots = all, slots = all) }
            }
        }
    }

    fun selectBatch(id: String) {
        _state.update { current ->
            val nextSubjects = subjectsForBatch(id)
            val nextSubjectId = if (current.selectedSubjectId == "ALL" || nextSubjects.any { it.subjectId == current.selectedSubjectId }) {
                current.selectedSubjectId
            } else {
                "ALL"
            }
            current.copy(selectedBatchId = id, selectedSubjectId = nextSubjectId)
        }
    }

    fun selectSubject(id: String) {
        _state.update { current ->
            val nextBatches = batchesForSubject(id)
            val nextBatchId = if (current.selectedBatchId == "ALL" || nextBatches.any { it.batchId == current.selectedBatchId }) {
                current.selectedBatchId
            } else {
                "ALL"
            }
            current.copy(selectedSubjectId = id, selectedBatchId = nextBatchId)
        }
    }

    fun subjectsForBatch(batchId: String): List<SubjectEntity> {
        if (batchId == "ALL") return _state.value.subjects
        val batch = _state.value.batches.firstOrNull { it.batchId == batchId } ?: return emptyList()
        return _state.value.subjects.filter { it.courseId == batch.courseId }
    }

    fun batchesForSubject(subjectId: String): List<BatchEntity> {
        if (subjectId == "ALL") return _state.value.batches
        val subject = _state.value.subjects.firstOrNull { it.subjectId == subjectId } ?: return emptyList()
        return _state.value.batches.filter { it.courseId == subject.courseId }
    }

    fun filteredSlots(): List<TimeSlotEntity> {
        val state = _state.value
        return state.allSlots.filter { slot ->
            val batchOk = state.selectedBatchId == "ALL" || slot.batchId == state.selectedBatchId
            val subjectOk = state.selectedSubjectId == "ALL" || slot.subjectId == state.selectedSubjectId
            batchOk && subjectOk
        }
    }

    fun slotsForDay(day: String) = filteredSlots().filter { it.day == day }

    /** Check conflict before save. Returns false if conflict found. */
    suspend fun checkAndSave(slot: TimeSlotEntity, isNew: Boolean): Boolean {
        _state.update { it.copy(isLoading = true, conflictMessage = null) }
        val conflict = repo.checkConflict(slot)
        return if (conflict != null) {
            _state.update { it.copy(isLoading = false, conflictMessage = conflict) }
            false
        } else {
            if (isNew) repo.saveSlot(slot) else repo.updateSlot(slot)
            _state.update { it.copy(isLoading = false, saveSuccess = true) }
            true
        }
    }

    suspend fun deleteSlot(slot: TimeSlotEntity) = repo.deleteSlot(slot)

    suspend fun moveSlot(slot: TimeSlotEntity, newDay: String, startHour: Int): Boolean {
        val startStr = if (startHour < 10) "0$startHour:00" else "$startHour:00"
        
        // Calculate new end time based on old duration roughly
        val oldStartParts = slot.startTime.split(":")
        val oldEndParts = slot.endTime.split(":")
        val durationMins = (oldEndParts[0].toInt() * 60 + oldEndParts[1].toInt()) - (oldStartParts[0].toInt() * 60 + oldStartParts[1].toInt())
        
        val newStartMins = startHour * 60
        val newEndMins = newStartMins + durationMins
        val endHour = newEndMins / 60
        val endMin = newEndMins % 60
        val endStr = "${if (endHour < 10) "0$endHour" else endHour}:${if (endMin < 10) "0$endMin" else endMin}"

        val newSlot = slot.copy(day = newDay, startTime = startStr, endTime = endStr)
        return checkAndSave(newSlot, isNew = false)
    }

    fun clearConflict()  { _state.update { it.copy(conflictMessage = null) } }
    fun clearSuccess()   { _state.update { it.copy(saveSuccess = false) } }

    fun buildNewSlot(batchId: String, day: String, subjectId: String, startTime: String, endTime: String, room: String): TimeSlotEntity {
        val sub = _state.value.subjects.firstOrNull { it.subjectId == subjectId }
        return TimeSlotEntity(
            slotId    = UUID.randomUUID().toString(),
            batchId   = batchId,
            day       = day,
            startTime = startTime,
            endTime   = endTime,
            subjectId = subjectId,
            teacherId = sub?.teacherId ?: UserSession.userId,
            room      = room
        )
    }
}
