package com.ims.app.data.repository

import com.ims.app.data.local.dao.UserDao
import com.ims.app.data.local.entity.UserEntity
import com.ims.app.session.UserSession

class AuthRepository(private val userDao: UserDao) {

    /** Returns the user on success, null on invalid credentials. */
    suspend fun login(email: String, password: String): UserEntity? {
        val user = userDao.login(email.trim(), password.trim()) ?: return null
        UserSession.userId   = user.userId
        UserSession.userName = user.name
        UserSession.role     = user.role
        UserSession.batchId  = user.batchId
        return user
    }

    fun logout() = UserSession.clear()
}
