package com.ims.app.data.repository

import com.ims.app.data.local.dao.AttendanceDao
import com.ims.app.data.local.dao.UserDao
import com.ims.app.data.local.entity.AttendanceRecordEntity
import com.ims.app.data.local.entity.AttendanceSessionEntity
import java.util.UUID

class AttendanceRepository(
    private val attendanceDao: AttendanceDao,
    private val userDao: UserDao,
) {
    fun getSessionsByBatch(batchId: String) = attendanceDao.getSessionsByBatch(batchId)
    fun getRecordsBySession(sessionId: String) = attendanceDao.getRecordsBySession(sessionId)
    fun getStudentsByBatch(batchId: String) = userDao.getStudentsByBatch(batchId)
    fun getStudentRecords(studentId: String, batchId: String) =
        attendanceDao.getStudentRecords(studentId, batchId)

    /** Persists one full attendance session and all its records. */
    suspend fun saveSession(
        batchId: String,
        subjectId: String,
        date: String,
        teacherId: String,
        records: Map<String, String>   // studentId → "PRESENT"|"ABSENT"
    ): String {
        val sessionId = UUID.randomUUID().toString()
        attendanceDao.insertSession(
            AttendanceSessionEntity(sessionId, batchId, subjectId, date, teacherId)
        )
        val recordEntities = records.entries.mapIndexed { i, (sid, status) ->
            AttendanceRecordEntity(UUID.randomUUID().toString(), sessionId, sid, status)
        }
        attendanceDao.insertRecords(recordEntities)
        return sessionId
    }

    /** Attendance % for a student in a subject (0–100). */
    suspend fun getStudentAttendancePct(studentId: String, batchId: String, subjectId: String): Int {
        val total   = attendanceDao.totalSessions(batchId, subjectId)
        if (total == 0) return 100
        val present = attendanceDao.presentCountInBatchSubject(studentId, batchId, subjectId)
        return (present * 100) / total
    }

    /** Overall attendance % for a student in a batch (0-100). */
    suspend fun getStudentOverallAttendancePct(studentId: String, batchId: String): Int {
        val total = attendanceDao.totalSessionsForBatch(batchId)
        if (total == 0) return 100
        val present = attendanceDao.presentCountForBatch(studentId, batchId)
        return (present * 100) / total
    }
}
