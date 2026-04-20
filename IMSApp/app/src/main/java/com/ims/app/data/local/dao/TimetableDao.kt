package com.ims.app.data.local.dao

import androidx.room.*
import com.ims.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TimetableDao {
    // Batches
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatches(batches: List<BatchEntity>)

    @Query("SELECT * FROM batches")
    fun getAllBatches(): Flow<List<BatchEntity>>

    // Subjects
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    @Query("SELECT * FROM subjects")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE courseId = :courseId")
    fun getSubjectsByCourse(courseId: String): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE subjectId = :id LIMIT 1")
    suspend fun getSubjectById(id: String): SubjectEntity?

    @Query("SELECT * FROM subjects WHERE teacherId = :teacherId")
    fun getSubjectsByTeacher(teacherId: String): Flow<List<SubjectEntity>>

    // TimeSlots
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlot(slot: TimeSlotEntity)

    @Update
    suspend fun updateSlot(slot: TimeSlotEntity)

    @Delete
    suspend fun deleteSlot(slot: TimeSlotEntity)

    @Query("SELECT * FROM time_slots WHERE batchId = :batchId")
    fun getSlotsByBatch(batchId: String): Flow<List<TimeSlotEntity>>

    @Query("SELECT * FROM time_slots")
    fun getAllSlots(): Flow<List<TimeSlotEntity>>

    @Query("SELECT * FROM time_slots WHERE teacherId = :teacherId AND day = :day AND slotId != :excludeId AND ((startTime < :endTime) AND (endTime > :startTime))")
    suspend fun getConflictingSlots(teacherId: String, day: String, startTime: String, endTime: String, excludeId: String): List<TimeSlotEntity>
}
