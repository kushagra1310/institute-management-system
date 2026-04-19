package com.ims.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "batches")
data class BatchEntity(
    @PrimaryKey val batchId: String,
    val name: String,
    val courseId: String
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val subjectId: String,
    val name: String,
    val courseId: String,
    val teacherId: String,
    val colorIndex: Int   // maps to SubjectColors list in Color.kt
)

@Entity(tableName = "time_slots")
data class TimeSlotEntity(
    @PrimaryKey val slotId: String,
    val batchId: String,
    val day: String,         // "MON","TUE","WED","THU","FRI"
    val startTime: String,   // "09:00"
    val endTime: String,     // "10:00"
    val subjectId: String,
    val teacherId: String,
    val room: String
)

@Entity(tableName = "attendance_sessions")
data class AttendanceSessionEntity(
    @PrimaryKey val sessionId: String,
    val batchId: String,
    val subjectId: String,
    val date: String,        // "yyyy-MM-dd"
    val teacherId: String
)

@Entity(tableName = "attendance_records")
data class AttendanceRecordEntity(
    @PrimaryKey val recordId: String,
    val sessionId: String,
    val studentId: String,
    val status: String,      // "PRESENT" | "ABSENT"
    val remark: String = ""
)
