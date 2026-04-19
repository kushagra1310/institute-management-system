package com.ims.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.navigation.NavController
import com.ims.app.ui.theme.*
import com.ims.app.ui.navigation.Screen

/** Dashboard stat card with a colored left border. */
@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(90.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(accentColor))
            Column(
                Modifier.padding(12.dp).fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                Text(value, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(label, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

/** Colored timetable slot cell. */
@Composable
fun TimetableCell(
    subjectName: String,
    room: String,
    startTime: String,
    endTime: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(Modifier.padding(8.dp)) {
            Text(subjectName, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1)
            Text("$startTime–$endTime", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
            Text(room, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
        }
    }
}

/** Section header with optional trailing action text. */
@Composable
fun SectionHeader(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        if (action != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(action, style = MaterialTheme.typography.labelMedium, color = Primary)
            }
        }
    }
}

/** Attendance % chip — color changes by threshold. */
@Composable
fun AttendancePctChip(pct: Int) {
    val (bg, fg) = when {
        pct >= 90 -> SuccessColor.copy(alpha = 0.15f) to SuccessColor
        pct >= 75 -> Primary.copy(alpha = 0.15f)       to Primary
        else      -> WarningColor.copy(alpha = 0.15f)  to WarningColor
    }
    Box(
        Modifier.background(bg, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text("$pct%", style = MaterialTheme.typography.labelMedium, color = fg)
    }
}

@Composable
fun BottomNavBar(navController: NavController, currentRoute: String) {
    NavigationBar(containerColor = SurfaceColor) {
        val items = listOf(
            Triple("Home", Icons.Default.Home, if (com.ims.app.session.UserSession.isTeacher) Screen.TeacherDashboard.route else Screen.StudentDashboard.route),
            Triple("Timetable", Icons.Default.CalendarToday, if (com.ims.app.session.UserSession.isTeacher) Screen.TeacherTimetable.route else Screen.StudentTimetable.route),
            Triple("Attendance", Icons.Default.CheckCircle, if (com.ims.app.session.UserSession.isTeacher) Screen.SelectBatch.route else Screen.StudentAttendanceSummary.route),
            Triple("Profile", Icons.Default.Person, "profile_placeholder")
        )
        
        items.forEach { (label, icon, route) ->
            val selected = currentRoute == route
            NavigationBarItem(
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                selected = selected,
                onClick = {
                    if (!selected && route != "profile_placeholder") {
                        navController.navigate(route) {
                            popUpTo(if (com.ims.app.session.UserSession.isTeacher) Screen.TeacherDashboard.route else Screen.StudentDashboard.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Primary,
                    selectedTextColor = Primary,
                    indicatorColor = Primary.copy(alpha = 0.15f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}
