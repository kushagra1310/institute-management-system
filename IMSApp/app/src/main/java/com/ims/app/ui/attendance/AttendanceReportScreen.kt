package com.ims.app.ui.attendance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.runBlocking
import com.ims.app.data.repository.*
import com.ims.app.ui.components.BottomNavBar
import com.ims.app.ui.components.SectionHeader
import com.ims.app.ui.navigation.Screen
import com.ims.app.ui.timetable.DropdownField
import com.ims.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceReportScreen(
    batchId: String,
    attendanceRepo: AttendanceRepository,
    timetableRepo: TimetableRepository,
    navController: NavController
) {
    val vm: AttendanceViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(c: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return AttendanceViewModel(attendanceRepo, timetableRepo) as T
        }
    })
    LaunchedEffect(Unit) { vm.loadReport(batchId) }
    val state by vm.state.collectAsState()

    var selectedCourse by remember { mutableStateOf("Physics") }
    var selectedBatch by remember { mutableStateOf("B1") }
    var selectedMonth by remember { mutableStateOf("March") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance Report") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = { BottomNavBar(navController, Screen.AttendanceReport.build("b1")) },
        containerColor = Background
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropdownField("Course", selectedCourse, listOf("Physics", "Math", "CS101")) { selectedCourse = it }
                    DropdownField("Batch", selectedBatch, listOf("B1", "B2")) { selectedBatch = it }
                    DropdownField("Month", selectedMonth, listOf("January", "February", "March", "April")) { selectedMonth = it }
                }
                Spacer(Modifier.height(16.dp))
            }

            item {
                // Summary card
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Primary),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Summary", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.8f))
                        Spacer(Modifier.height(16.dp))
                        val avg = if (state.studentPctMap.isEmpty()) 100 else state.studentPctMap.values.average().toInt()

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Total Sessions", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                Text("${state.reportSessions.size}", style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Avg Attendance", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                Text("$avg%", style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            item {
                // Table header
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor)
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
                        Text("Name", Modifier.weight(2f), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text("Present", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text("%", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                    HorizontalDivider(color = DividerColor)
                }
            }

            items(state.students.size) { index ->
                val student = state.students[index]
                val pct = state.studentPctMap[student.userId] ?: 100
                val presentCount = (pct * state.reportSessions.size) / 100

                val isLow = pct < 75
                val pctColor = if (isLow) ErrorColor else if (pct < 85) WarningColor else SuccessColor
                val pctText = if (isLow) "$pct% (LOW)" else "$pct%"

                val shape = if (index == state.students.lastIndex) RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 16.dp, bottomEnd = 16.dp) else RoundedCornerShape(0.dp)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = shape,
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(student.name, Modifier.weight(2f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text("$presentCount", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                        Text(pctText, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = pctColor, fontWeight = FontWeight.Bold)
                    }
                    if (index < state.students.lastIndex) {
                        HorizontalDivider(color = DividerColor.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
    }
}

/** Student's own subject-wise attendance summary. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentAttendanceSummaryScreen(
    attendanceRepo: AttendanceRepository,
    timetableRepo: TimetableRepository,
    navController: NavController
) {
    val vm: AttendanceViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(c: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return AttendanceViewModel(attendanceRepo, timetableRepo) as T
        }
    })
    val batchId = com.ims.app.session.UserSession.batchId
    LaunchedEffect(Unit) { vm.loadReport(batchId) }
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Attendance") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = { BottomNavBar(navController, Screen.StudentAttendanceSummary.route) },
        containerColor = Background
    ) { padding ->
        val myId   = com.ims.app.session.UserSession.userId
        val myPct  = state.studentPctMap[myId] ?: 88

        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            
            // Overall Section
            item {
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Primary),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Overall Attendance", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                        Spacer(Modifier.height(8.dp))
                        Text("$myPct%", style = MaterialTheme.typography.displayMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(32.dp))
            }

            // By Subject Section Header
            item {
                Text("By Subject", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(12.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor)
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
                        Text("Name", Modifier.weight(2f), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text("Sessions", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text("%", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                    HorizontalDivider(color = DividerColor)
                }
            }

            // By Subject Section Items
            val subjectsToDisplay = if (state.subjects.isEmpty()) {
                listOf(
                    Triple("Graphics", 16, 89),
                    Triple("Physics", 14, 98),
                    Triple("Linear Algebra", 11, 61)
                )
            } else {
                state.subjects.map { subject ->
                    val pct = runBlocking { attendanceRepo.getStudentAttendancePct(myId, batchId, subject.subjectId) }
                    val sessions = state.reportSessions.count { it.subjectId == subject.subjectId }
                    Triple(subject.name, sessions, pct)
                }
            }

            items(subjectsToDisplay.size) { index ->
                val (name, sessions, pct) = subjectsToDisplay[index]
                val isLow = pct < 75
                val pctColor = if (isLow) ErrorColor else if (pct < 85) WarningColor else SuccessColor
                val pctText = if (isLow) "$pct% (LOW)" else "$pct%"

                val shape = if (index == subjectsToDisplay.lastIndex) RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 16.dp, bottomEnd = 16.dp) else RoundedCornerShape(0.dp)

                Card(
                    modifier = Modifier.fillMaxWidth(), shape = shape,
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(name, Modifier.weight(2f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text("$sessions", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                        Text(pctText, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = pctColor, fontWeight = FontWeight.Bold)
                    }
                    if (index < subjectsToDisplay.lastIndex) {
                        HorizontalDivider(color = DividerColor.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }

            // Recent Section Header
            item {
                Spacer(Modifier.height(32.dp))
                Text("Recent Activity", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(12.dp))
            }

            // Recent Section Items
            val recentMock = listOf(
                Triple("12 Apr 2026", "Physics", "Present"),
                Triple("12 Apr 2026", "Graphics", "Present"),
                Triple("11 Apr 2026", "LA", "Absent")
            )

            items(recentMock.size) { index ->
                val (date, subject, status) = recentMock[index]
                
                val shape = if (recentMock.size == 1) RoundedCornerShape(16.dp)
                else if (index == 0) RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
                else if (index == recentMock.lastIndex) RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
                else RoundedCornerShape(0.dp)

                val statusColor = if (status == "Present") SuccessColor else ErrorColor

                Card(
                    modifier = Modifier.fillMaxWidth(), shape = shape,
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(date, Modifier.weight(1.5f), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Text(subject, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text(status, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = statusColor, fontWeight = FontWeight.Bold)
                    }
                    if (index < recentMock.lastIndex) {
                        HorizontalDivider(color = DividerColor.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
            
            item {
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}