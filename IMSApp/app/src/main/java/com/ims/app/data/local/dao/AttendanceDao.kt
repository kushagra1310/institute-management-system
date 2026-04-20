package com.ims.app.data.local.dao

import androidx.room.*
import com.ims.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: AttendanceSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<AttendanceRecordEntity>)

    /** All sessions for a batch, ordered newest first. */
    @Query("SELECT * FROM attendance_sessions WHERE batchId = :batchId ORDER BY date DESC")
    fun getSessionsByBatch(batchId: String): Flow<List<AttendanceSessionEntity>>

    /** Records for a specific session. */
    @Query("SELECT * FROM attendance_records WHERE sessionId = :sessionId")
    fun getRecordsBySession(sessionId: String): Flow<List<AttendanceRecordEntity>>

    /** How many sessions exist for a batch+subject. */
    @Query("SELECT COUNT(*) FROM attendance_sessions WHERE batchId = :batchId AND subjectId = :subjectId")
    suspend fun totalSessions(batchId: String, subjectId: String): Int

    /** How many sessions a student was present in for a given subject. */
    @Query("""
        SELECT COUNT(*) FROM attendance_records ar
        JOIN attendance_sessions s ON ar.sessionId = s.sessionId
        WHERE ar.studentId = :studentId AND s.subjectId = :subjectId AND ar.status = 'PRESENT'
    """)
    suspend fun presentCount(studentId: String, subjectId: String): Int

    @Query("""
        SELECT COUNT(*) FROM attendance_records ar
        JOIN attendance_sessions s ON ar.sessionId = s.sessionId
        WHERE ar.studentId = :studentId
          AND s.batchId = :batchId
          AND s.subjectId = :subjectId
          AND ar.status = 'PRESENT'
    """)
    suspend fun presentCountInBatchSubject(studentId: String, batchId: String, subjectId: String): Int

    @Query("SELECT COUNT(*) FROM attendance_sessions WHERE batchId = :batchId")
    suspend fun totalSessionsForBatch(batchId: String): Int

    @Query("""
        SELECT COUNT(*) FROM attendance_records ar
        JOIN attendance_sessions s ON ar.sessionId = s.sessionId
        WHERE ar.studentId = :studentId
          AND s.batchId = :batchId
          AND ar.status = 'PRESENT'
    """)
    suspend fun presentCountForBatch(studentId: String, batchId: String): Int

    /** All sessions the student's batch has, with student's status per session. */
    @Query("""
        SELECT ar.* FROM attendance_records ar
        JOIN attendance_sessions s ON ar.sessionId = s.sessionId
        WHERE ar.studentId = :studentId AND s.batchId = :batchId
        ORDER BY s.date DESC
    """)
    fun getStudentRecords(studentId: String, batchId: String): Flow<List<AttendanceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<AttendanceSessionEntity>)
}
