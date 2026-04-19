package com.ims.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ims.app.data.local.dao.*
import com.ims.app.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        BatchEntity::class,
        SubjectEntity::class,
        TimeSlotEntity::class,
        AttendanceSessionEntity::class,
        AttendanceRecordEntity::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun timetableDao(): TimetableDao
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "ims_db")
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
