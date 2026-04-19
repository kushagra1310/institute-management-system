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
    val subjects: List<SubjectEntity>    = emptyList(),
    val batches: List<BatchEntity>       = emptyList(),
    val selectedBatchId: String          = "b1",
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
                _state.update { it.copy(batches = batches) }
            }
        }
        viewModelScope.launch {
            val subjectsFlow = if (UserSession.isTeacher)
                repo.getSubjectsByTeacher(UserSession.userId)
            else repo.getAllSubjects()

            subjectsFlow.collect { subs -> _state.update { it.copy(subjects = subs) } }
        }
        loadSlots("b1")
    }

    fun selectBatch(id: String) {
        _state.update { it.copy(selectedBatchId = id) }
        loadSlots(id)
    }

    private fun loadSlots(batchId: String) {
        viewModelScope.launch {
            repo.getSlotsByBatch(batchId).collect { slots ->
                _state.update { it.copy(slots = slots) }
            }
        }
    }

    fun slotsForDay(day: String) = _state.value.slots.filter { it.day == day }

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
