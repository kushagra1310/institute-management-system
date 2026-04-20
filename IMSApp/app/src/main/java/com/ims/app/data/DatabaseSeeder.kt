package com.ims.app.data

import com.ims.app.data.local.AppDatabase
import com.ims.app.data.local.entity.*

object DatabaseSeeder {

    suspend fun seed(db: AppDatabase) {
        seedUsers(db)
        seedBatchesAndSubjects(db)
        seedTimetable(db)
        seedAttendanceHistory(db)
    }

    private suspend fun seedUsers(db: AppDatabase) {
        db.userDao().insertAll(listOf(
            UserEntity("t1", "Ananya Sharma", "ananya@ims.edu", "teacher123", "TEACHER"),
            UserEntity("t2", "Rahul Gupta",  "rahul@ims.edu",  "teacher123", "TEACHER"),
            UserEntity("s1", "Aarav Shah",    "aarav@ims.edu",   "student123", "STUDENT", "b1"),
            UserEntity("s2", "Diya Patel",    "diya@ims.edu",    "student123", "STUDENT", "b1"),
            UserEntity("s3", "Karan Mehta",   "karan@ims.edu",   "student123", "STUDENT", "b1"),
            UserEntity("s4", "Priya Singh",   "priya@ims.edu",   "student123", "STUDENT", "b1"),
            UserEntity("s5", "Rohan Joshi",   "rohan@ims.edu",   "student123", "STUDENT", "b1"),
            UserEntity("s6", "Neha Iyer",     "neha@ims.edu",    "student123", "STUDENT", "b2"),
            UserEntity("s7", "Vikram Rao",    "vikram@ims.edu",  "student123", "STUDENT", "b2"),
            UserEntity("s8", "Isha Nair",     "isha@ims.edu",    "student123", "STUDENT", "b3"),
        ))
    }

    private suspend fun seedBatchesAndSubjects(db: AppDatabase) {
        db.timetableDao().insertBatches(listOf(
            BatchEntity("b1", "B.Tech CS — Year 2", "cs101"),
            BatchEntity("b2", "B.Tech ECE — Year 2", "ece202"),
            BatchEntity("b3", "B.Tech ME — Year 2", "me303"),
        ))
        db.timetableDao().insertSubjects(listOf(
            SubjectEntity("sub1", "Graphics", "cs101", "t1", 0),
            SubjectEntity("sub2", "Physics", "cs101", "t1", 1),
            SubjectEntity("sub3", "Linear Algebra", "cs101", "t2", 2),
            SubjectEntity("sub4", "Signals", "ece202", "t1", 3),
            SubjectEntity("sub5", "Circuit Theory", "ece202", "t2", 4),
            SubjectEntity("sub6", "Thermodynamics", "me303", "t1", 5),
        ))
    }

    private suspend fun seedTimetable(db: AppDatabase) {
        val slots = listOf(
            TimeSlotEntity("sl1",  "b1", "MON", "09:00", "10:00", "sub2", "t1", "Room 201"),
            TimeSlotEntity("sl2",  "b1", "MON", "11:00", "12:00", "sub1", "t1", "Room 105"),
            TimeSlotEntity("sl3",  "b1", "TUE", "09:00", "10:00", "sub3", "t2", "Room 301"),
            TimeSlotEntity("sl4",  "b1", "TUE", "11:00", "12:00", "sub1", "t1", "Room 105"),
            TimeSlotEntity("sl5",  "b1", "WED", "09:00", "10:00", "sub2", "t1", "Room 201"),
            TimeSlotEntity("sl6",  "b1", "WED", "14:00", "15:00", "sub3", "t2", "Room 301"),
            TimeSlotEntity("sl7",  "b1", "THU", "10:00", "11:00", "sub1", "t1", "Room 105"),
            TimeSlotEntity("sl8",  "b1", "THU", "12:00", "13:00", "sub2", "t1", "Room 201"),
            TimeSlotEntity("sl9",  "b1", "FRI", "09:00", "10:00", "sub3", "t2", "Room 301"),
            TimeSlotEntity("sl10", "b1", "FRI", "11:00", "12:00", "sub1", "t1", "Room 105"),
            TimeSlotEntity("sl11", "b2", "MON", "10:00", "11:00", "sub4", "t1", "Room 210"),
            TimeSlotEntity("sl12", "b2", "TUE", "12:00", "13:00", "sub5", "t2", "Room 305"),
            TimeSlotEntity("sl13", "b2", "THU", "09:00", "10:00", "sub4", "t1", "Room 210"),
            TimeSlotEntity("sl14", "b3", "MON", "12:00", "13:00", "sub6", "t1", "Room 410"),
            TimeSlotEntity("sl15", "b3", "WED", "10:00", "11:00", "sub6", "t1", "Room 410"),
        )
        slots.forEach { db.timetableDao().insertSlot(it) }
    }

    private suspend fun seedAttendanceHistory(db: AppDatabase) {
        // 10 past sessions with realistic present/absent split
        val sessions = listOf(
            AttendanceSessionEntity("sess1",  "b1", "sub2", "2026-04-07", "t1"),
            AttendanceSessionEntity("sess2",  "b1", "sub1", "2026-04-07", "t1"),
            AttendanceSessionEntity("sess3",  "b1", "sub3", "2026-04-08", "t2"),
            AttendanceSessionEntity("sess4",  "b1", "sub1", "2026-04-08", "t1"),
            AttendanceSessionEntity("sess5",  "b1", "sub2", "2026-04-09", "t1"),
            AttendanceSessionEntity("sess6",  "b1", "sub3", "2026-04-09", "t2"),
            AttendanceSessionEntity("sess7",  "b1", "sub1", "2026-04-10", "t1"),
            AttendanceSessionEntity("sess8",  "b1", "sub2", "2026-04-10", "t1"),
            AttendanceSessionEntity("sess9",  "b1", "sub3", "2026-04-11", "t2"),
            AttendanceSessionEntity("sess10", "b1", "sub1", "2026-04-11", "t1"),
        )
        db.attendanceDao().insertSessions(sessions)

        val students = listOf("s1","s2","s3","s4","s5")
        // Karan (s3) is low-attendance on Chemistry
        val overrides = mapOf("sess3-s3" to "ABSENT", "sess6-s3" to "ABSENT", "sess9-s3" to "ABSENT")
        var recId = 1
        for (sess in sessions) {
            val records = students.map { sid ->
                val key = "${sess.sessionId}-$sid"
                AttendanceRecordEntity("rec${recId++}", sess.sessionId, sid, overrides[key] ?: "PRESENT")
            }
            db.attendanceDao().insertRecords(records)
        }
    }
}
