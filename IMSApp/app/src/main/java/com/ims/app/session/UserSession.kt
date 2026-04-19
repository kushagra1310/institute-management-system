package com.ims.app.session

/** Singleton holding the authenticated user for the entire app session. */
object UserSession {
    var userId: String = ""
    var userName: String = ""
    var role: String = ""          // "TEACHER" | "STUDENT"
    var batchId: String = ""       // relevant for students

    val isTeacher get() = role == "TEACHER"
    val isStudent get() = role == "STUDENT"

    fun clear() {
        userId = ""; userName = ""; role = ""; batchId = ""
    }
}
