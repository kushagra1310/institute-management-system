package com.ims.app.data.local.dao

import androidx.room.*
import com.ims.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = 'STUDENT' AND batchId = :batchId")
    fun getStudentsByBatch(batchId: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE userId = :id LIMIT 1")
    suspend fun getById(id: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserEntity>)
}
