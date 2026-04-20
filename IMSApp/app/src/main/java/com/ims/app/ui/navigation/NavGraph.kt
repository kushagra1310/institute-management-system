package com.ims.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ims.app.data.local.AppDatabase
import com.ims.app.data.repository.*
import com.ims.app.ui.attendance.*
import com.ims.app.ui.auth.LoginScreen
import com.ims.app.ui.dashboard.StudentDashboardScreen
import com.ims.app.ui.dashboard.TeacherDashboardScreen
import com.ims.app.ui.timetable.*

@Composable
fun NavGraph(db: AppDatabase) {
    val navController = rememberNavController()

    // Repositories (manual DI — no Hilt needed for prototype)
    val authRepo       = AuthRepository(db.userDao())
    val timetableRepo  = TimetableRepository(db.timetableDao())
    val attendanceRepo = AttendanceRepository(db.attendanceDao(), db.userDao())

    NavHost(navController = navController, startDestination = Screen.Login.route) {

        composable(Screen.Login.route) {
            LoginScreen(authRepo = authRepo, navController = navController)
        }

        composable(Screen.TeacherDashboard.route) {
            TeacherDashboardScreen(
                timetableRepo = timetableRepo, navController = navController,
                onLogout = {
                    authRepo.logout()
                    navController.navigate(Screen.Login.route) { popUpTo(0) }
                }
            )
        }

        composable(Screen.StudentDashboard.route) {
            StudentDashboardScreen(
                timetableRepo = timetableRepo, attendanceRepo = attendanceRepo,
                navController = navController,
                onLogout = {
                    authRepo.logout()
                    navController.navigate(Screen.Login.route) { popUpTo(0) }
                }
            )
        }

        composable(Screen.TeacherTimetable.route) {
            TeacherTimetableScreen(repo = timetableRepo, navController = navController)
        }

        composable(Screen.StudentTimetable.route) {
            StudentTimetableScreen(repo = timetableRepo, navController = navController)
        }

        composable(
            route = Screen.AddEditSlot.route,
            arguments = listOf(navArgument("slotId") { type = NavType.StringType; defaultValue = "" })
        ) { backStack ->
            val slotId = backStack.arguments?.getString("slotId") ?: ""
            AddEditSlotScreen(slotId = slotId, repo = timetableRepo, navController = navController)
        }

        composable(Screen.SelectBatch.route) {
            SelectBatchScreen(timetableRepo = timetableRepo, navController = navController)
        }

        composable(
            route = Screen.MarkAttendance.route,
            arguments = listOf(
                navArgument("batchId")   { type = NavType.StringType },
                navArgument("subjectId") { type = NavType.StringType },
            )
        ) { backStack ->
            MarkAttendanceScreen(
                batchId   = backStack.arguments!!.getString("batchId")!!,
                subjectId = backStack.arguments!!.getString("subjectId")!!,
                repo      = attendanceRepo,
                timetableRepo = timetableRepo,
                navController = navController
            )
        }

        composable(
            route = Screen.AttendanceConfirmation.route,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { backStack ->
            AttendanceConfirmationScreen(
                sessionId     = backStack.arguments!!.getString("sessionId")!!,
                attendanceRepo = attendanceRepo,
                navController  = navController
            )
        }

        composable(
            route = Screen.AttendanceReport.route,
            arguments = listOf(navArgument("batchId") { type = NavType.StringType })
        ) { backStack ->
            AttendanceReportScreen(
                batchId        = backStack.arguments!!.getString("batchId")!!,
                attendanceRepo = attendanceRepo,
                timetableRepo  = timetableRepo,
                navController  = navController
            )
        }

        composable(Screen.StudentAttendanceSummary.route) {
            StudentAttendanceSummaryScreen(
                attendanceRepo = attendanceRepo,
                timetableRepo  = timetableRepo,
                navController  = navController
            )
        }
    }
}
