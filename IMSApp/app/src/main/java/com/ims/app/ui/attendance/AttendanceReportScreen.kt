package com.ims.app.ui.attendance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.ims.app.data.repository.*
import com.ims.app.ui.components.BottomNavBar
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
    var selectedBatchId by remember { mutableStateOf(batchId) }
    var selectedSubjectId by remember { mutableStateOf("ALL") }
    var selectedMonth by remember { mutableStateOf("All") }

    LaunchedEffect(selectedBatchId) {
        vm.loadReport(selectedBatchId)
    }
    val state by vm.state.collectAsState()

    val selectedBatch = state.batches.firstOrNull { it.batchId == selectedBatchId }
    val subjectsForBatch = if (selectedBatch == null) state.subjects else state.subjects.filter { it.courseId == selectedBatch.courseId }
    val filteredSessionCount = if (selectedSubjectId == "ALL") {
        state.reportSessions.size
    } else {
        state.reportSessions.count { it.subjectId == selectedSubjectId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance Report") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = { BottomNavBar(navController, Screen.AttendanceReport.build(selectedBatchId)) },
        containerColor = Background
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val subjectOptions = listOf("All Subjects") + subjectsForBatch.map { it.name }
                    val selectedSubjectName = if (selectedSubjectId == "ALL") "All Subjects" else {
                        subjectsForBatch.firstOrNull { it.subjectId == selectedSubjectId }?.name ?: "All Subjects"
                    }
                    DropdownField("Subject", selectedSubjectName, subjectOptions) { picked ->
                        selectedSubjectId = if (picked == "All Subjects") {
                            "ALL"
                        } else {
                            subjectsForBatch.firstOrNull { it.name == picked }?.subjectId ?: "ALL"
                        }
                    }

                    val batchOptions = state.batches.map { it.name }
                    val selectedBatchName = state.batches.firstOrNull { it.batchId == selectedBatchId }?.name ?: batchId
                    DropdownField("Batch", selectedBatchName, batchOptions) { picked ->
                        selectedBatchId = state.batches.firstOrNull { it.name == picked }?.batchId ?: selectedBatchId
                        selectedSubjectId = "ALL"
                    }

                    DropdownField("Month", selectedMonth, listOf("All", "January", "February", "March", "April")) { selectedMonth = it }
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
                                Text("$filteredSessionCount", style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.Bold)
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
                val pct = if (selectedSubjectId == "ALL") {
                    state.studentPctMap[student.userId] ?: 100
                } else {
                    state.subjectPctMap["${student.userId}_$selectedSubjectId"] ?: 100
                }
                val presentCount = (pct * filteredSessionCount) / 100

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
    val myId = com.ims.app.session.UserSession.userId // Properly scoped ID
    
    LaunchedEffect(Unit) { vm.loadReport(batchId) }
    val state by vm.state.collectAsState()

    // Database flow collected safely outside LazyColumn
    val myRecords by attendanceRepo.getStudentRecords(myId, batchId).collectAsState(initial = emptyList())

    // Data mapped safely outside LazyColumn
    val recentActivity = myRecords.mapNotNull { record ->
        val session = state.reportSessions.firstOrNull { it.sessionId == record.sessionId }
        if (session != null) {
            val subjectName = state.subjects.firstOrNull { it.subjectId == session.subjectId }?.name ?: "Unknown"
            val displayStatus = if (record.status.equals("PRESENT", ignoreCase = true)) "Present" else "Absent"
            Triple(session.date, subjectName, displayStatus)
        } else {
            null
        }
    }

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

        val myPct  = state.studentPctMap[myId] ?: 100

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
            val batch = state.batches.firstOrNull { it.batchId == batchId }
            val subjectsToDisplay = (if (batch == null) state.subjects else state.subjects.filter { it.courseId == batch.courseId }).map { subject ->
                val pct = state.subjectPctMap["${myId}_${subject.subjectId}"] ?: 100
                val sessions = state.reportSessions.count { it.subjectId == subject.subjectId }
                Triple(subject.name, sessions, pct)
            }

            if (subjectsToDisplay.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor)
                    ) {
                        Text(
                            "No attendance sessions found for your subjects yet.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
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

            // Recent Section Items rendered from pre-mapped state
            if (recentActivity.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor)
                    ) {
                        Text(
                            "No recent attendance records found.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            items(recentActivity.size) { index ->
                val (date, subject, status) = recentActivity[index]
                
                val shape = if (recentActivity.size == 1) RoundedCornerShape(16.dp)
                else if (index == 0) RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
                else if (index == recentActivity.lastIndex) RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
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
                    if (index < recentActivity.lastIndex) {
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