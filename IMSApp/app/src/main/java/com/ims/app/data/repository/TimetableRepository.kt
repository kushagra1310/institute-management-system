package com.ims.app.data.repository

import com.ims.app.data.local.dao.TimetableDao
import com.ims.app.data.local.entity.TimeSlotEntity
import kotlinx.coroutines.flow.Flow

class TimetableRepository(private val dao: TimetableDao) {

    fun getAllBatches()                     = dao.getAllBatches()
    fun getAllSubjects()                    = dao.getAllSubjects()
    fun getSubjectsByCourse(courseId: String) = dao.getSubjectsByCourse(courseId)
    fun getSubjectsByTeacher(tid: String)  = dao.getSubjectsByTeacher(tid)
    fun getSlotsByBatch(batchId: String)   = dao.getSlotsByBatch(batchId)
    fun getAllSlots()                      = dao.getAllSlots()

    suspend fun getSubjectById(id: String) = dao.getSubjectById(id)

    /** Returns a conflict message or null if safe to save. */
    suspend fun checkConflict(slot: TimeSlotEntity): String? {
        val conflicts = dao.getConflictingSlots(
            slot.teacherId, slot.day, slot.startTime, slot.endTime, slot.slotId
        )
        return if (conflicts.isEmpty()) null
        else "Teacher conflict on ${slot.day} ${conflicts.first().startTime}–${conflicts.first().endTime}"
    }

    suspend fun saveSlot(slot: TimeSlotEntity)   = dao.insertSlot(slot)
    suspend fun updateSlot(slot: TimeSlotEntity) = dao.updateSlot(slot)
    suspend fun deleteSlot(slot: TimeSlotEntity) = dao.deleteSlot(slot)
}
